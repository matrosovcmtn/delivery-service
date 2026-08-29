package com.dstack.deliverycalc.adapter.telegram;

import com.dstack.deliverycalc.domain.model.City;
import com.dstack.deliverycalc.domain.model.Quote;
import com.dstack.deliverycalc.domain.model.UrgencyOption;
import java.util.ArrayList;
import java.util.List;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;

/** Inline keyboards for each step of the flow. */
final class BotKeyboards {

    /**
     * Hours offered as buttons. The last one is open-ended in the label
     * ("5 ч+") because a bot can't host a stepper — anyone needing more says
     * so in the chat with the courier.
     */
    private static final int HOUR_CHOICES = 4;

    private BotKeyboards() {
    }

    static InlineKeyboardMarkup start() {
        return InlineKeyboardMarkup.builder()
                .keyboardRow(new InlineKeyboardRow(button(BotMessages.START_BUTTON, BotCallback.START_QUOTE)))
                .build();
    }

    /**
     * One button per route rather than two selects: with two active cities
     * that is four buttons and one tap, where the website's dropdowns would
     * be two. The website keeps selects because they scale with more cities.
     */
    static InlineKeyboardMarkup routes(List<City> cities) {
        List<InlineKeyboardRow> rows = new ArrayList<>();
        for (City city : cities) {
            rows.add(new InlineKeyboardRow(button(
                    BotMessages.sameCityRouteLabel(city.name()),
                    new BotCallback.Route(city.id(), city.id()).data())));
        }
        for (City origin : cities) {
            for (City destination : cities) {
                if (origin.id() != destination.id()) {
                    rows.add(new InlineKeyboardRow(button(
                            BotMessages.intercityRouteLabel(origin.name(), destination.name()),
                            new BotCallback.Route(origin.id(), destination.id()).data())));
                }
            }
        }
        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }

    static InlineKeyboardMarkup hours(int minimumHours) {
        InlineKeyboardRow row = new InlineKeyboardRow();
        for (int offset = 0; offset < HOUR_CHOICES; offset++) {
            int hours = minimumHours + offset;
            boolean last = offset == HOUR_CHOICES - 1;
            row.add(button(last ? BotMessages.openEndedHoursLabel(hours) : BotMessages.hoursLabel(hours),
                    new BotCallback.Hours(hours).data()));
        }
        return InlineKeyboardMarkup.builder().keyboardRow(row).build();
    }

    static InlineKeyboardMarkup urgency(List<UrgencyOption> options) {
        List<InlineKeyboardRow> rows = options.stream()
                .map(option -> new InlineKeyboardRow(
                        button(option.label(), new BotCallback.Urgency(option.code()).data())))
                .toList();
        return InlineKeyboardMarkup.builder().keyboard(rows).build();
    }

    /**
     * The result screen: a URL button to the courier (a link the user taps —
     * the bot never messages him) and a restart button.
     */
    static InlineKeyboardMarkup result(String courierUsername, Quote quote) {
        return InlineKeyboardMarkup.builder()
                .keyboardRow(new InlineKeyboardRow(InlineKeyboardButton.builder()
                        .text(BotMessages.COURIER_BUTTON)
                        .url(BotMessages.courierDeepLink(courierUsername, quote))
                        .build()))
                .keyboardRow(new InlineKeyboardRow(
                        button(BotMessages.RESTART_BUTTON, BotCallback.START_QUOTE)))
                .build();
    }

    static InlineKeyboardMarkup restart() {
        return InlineKeyboardMarkup.builder()
                .keyboardRow(new InlineKeyboardRow(button(BotMessages.START_BUTTON, BotCallback.START_QUOTE)))
                .build();
    }

    private static InlineKeyboardButton button(String text, String callbackData) {
        return InlineKeyboardButton.builder().text(text).callbackData(callbackData).build();
    }
}
