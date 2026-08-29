package com.dstack.deliverycalc.adapter.telegram;

import com.dstack.deliverycalc.application.InvalidQuoteRequestException;
import com.dstack.deliverycalc.application.port.in.CalculateQuoteCommand;
import com.dstack.deliverycalc.application.port.in.CalculateQuoteUseCase;
import com.dstack.deliverycalc.application.port.in.ListCitiesUseCase;
import com.dstack.deliverycalc.application.port.in.ListPricingOptionsUseCase;
import com.dstack.deliverycalc.domain.model.Quote;
import java.util.List;
import java.util.OptionalInt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

/**
 * The Telegram bot: a second inbound adapter over the same
 * {@link CalculateQuoteUseCase} the REST controller uses. It collects taps
 * and renders results — it never prices anything itself, and it never
 * messages the courier (SPEC §4.1).
 */
public class DeliveryBot implements LongPollingSingleThreadUpdateConsumer {

    private static final Logger log = LoggerFactory.getLogger(DeliveryBot.class);

    private final CalculateQuoteUseCase calculateQuote;
    private final ListCitiesUseCase listCities;
    private final ListPricingOptionsUseCase listPricingOptions;
    private final BotConversations conversations;
    private final TelegramClient client;
    private final String courierUsername;

    public DeliveryBot(CalculateQuoteUseCase calculateQuote,
                       ListCitiesUseCase listCities,
                       ListPricingOptionsUseCase listPricingOptions,
                       BotConversations conversations,
                       TelegramClient client,
                       String courierUsername) {
        this.calculateQuote = calculateQuote;
        this.listCities = listCities;
        this.listPricingOptions = listPricingOptions;
        this.conversations = conversations;
        this.client = client;
        this.courierUsername = courierUsername;
    }

    @Override
    public void consume(Update update) {
        try {
            if (update.hasMessage() && update.getMessage().hasText()) {
                onCommand(update.getMessage().getChatId(), update.getMessage().getText());
            } else if (update.hasCallbackQuery()) {
                var query = update.getCallbackQuery();
                // Acknowledge first so the button stops spinning even if the
                // work below fails.
                acknowledge(query.getId());
                onCallback(query.getMessage().getChatId(), query.getData());
            }
        } catch (Exception e) {
            log.warn("Failed to handle a Telegram update", e);
        }
    }

    private void onCommand(long chatId, String text) {
        // Any text at all restarts the flow: this bot has no free-text input,
        // so a typed message means the user wants to begin.
        if (text.startsWith("/start")) {
            send(chatId, BotMessages.GREETING, BotKeyboards.start());
        } else {
            send(chatId, BotMessages.CHOOSE_ROUTE, BotKeyboards.routes(listCities.activeCities()));
        }
    }

    private void onCallback(long chatId, String data) {
        var callback = BotCallback.parse(data);
        if (callback.isEmpty()) {
            send(chatId, BotMessages.SESSION_EXPIRED, BotKeyboards.restart());
            return;
        }
        switch (callback.get()) {
            case BotCallback.Restart ignored -> {
                conversations.clear(chatId);
                send(chatId, BotMessages.CHOOSE_ROUTE, BotKeyboards.routes(listCities.activeCities()));
            }
            case BotCallback.Route route -> onRoute(chatId, route);
            case BotCallback.Hours hours -> onHours(chatId, hours);
            case BotCallback.Urgency urgency -> onUrgency(chatId, urgency);
        }
    }

    private void onRoute(long chatId, BotCallback.Route route) {
        conversations.startRoute(chatId, route.originCityId(), route.destinationCityId());
        if (route.originCityId() == route.destinationCityId()) {
            int minimumHours = listPricingOptions.pricingOptions().hourlyRate().minimumHours();
            send(chatId, BotMessages.CHOOSE_HOURS, BotKeyboards.hours(minimumHours));
        } else {
            // Intercity is a fixed per-route fee, so hours never come up.
            sendUrgency(chatId);
        }
    }

    private void onHours(long chatId, BotCallback.Hours hours) {
        if (conversations.setHours(chatId, hours.hours()).isEmpty()) {
            send(chatId, BotMessages.SESSION_EXPIRED, BotKeyboards.restart());
            return;
        }
        sendUrgency(chatId);
    }

    private void onUrgency(long chatId, BotCallback.Urgency urgency) {
        var draft = conversations.find(chatId);
        if (draft.isEmpty()) {
            send(chatId, BotMessages.SESSION_EXPIRED, BotKeyboards.restart());
            return;
        }
        var command = toCommand(draft.get(), urgency.code());
        try {
            Quote quote = calculateQuote.calculate(command);
            conversations.clear(chatId);
            send(chatId, BotMessages.renderQuote(quote),
                    BotKeyboards.result(courierUsername, quote));
        } catch (InvalidQuoteRequestException e) {
            log.info("Bot quote rejected for chat {}: {} {}", chatId, e.field(), e.getMessage());
            conversations.clear(chatId);
            send(chatId, BotMessages.CALCULATION_FAILED, BotKeyboards.restart());
        }
    }

    /** Visible for testing: the command the adapter hands to the use case. */
    static CalculateQuoteCommand toCommand(BotConversations.Draft draft, String urgencyCode) {
        return new CalculateQuoteCommand(
                draft.originCityId(),
                draft.destinationCityId(),
                draft.isSameCity() ? draft.hours() : OptionalInt.empty(),
                urgencyCode);
    }

    private void sendUrgency(long chatId) {
        List<com.dstack.deliverycalc.domain.model.UrgencyOption> options =
                listPricingOptions.pricingOptions().urgencyOptions();
        send(chatId, BotMessages.CHOOSE_URGENCY, BotKeyboards.urgency(options));
    }

    private void send(long chatId, String text, InlineKeyboardMarkup keyboard) {
        try {
            client.execute(SendMessage.builder()
                    .chatId(chatId)
                    .text(text)
                    .parseMode("Markdown")
                    .replyMarkup(keyboard)
                    .build());
        } catch (TelegramApiException e) {
            log.warn("Failed to send a Telegram message to chat {}", chatId, e);
        }
    }

    private void acknowledge(String callbackQueryId) {
        try {
            client.execute(AnswerCallbackQuery.builder().callbackQueryId(callbackQueryId).build());
        } catch (TelegramApiException e) {
            log.debug("Failed to acknowledge callback {}", callbackQueryId, e);
        }
    }
}
