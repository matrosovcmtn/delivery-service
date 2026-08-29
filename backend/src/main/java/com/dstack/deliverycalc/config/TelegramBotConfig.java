package com.dstack.deliverycalc.config;

import com.dstack.deliverycalc.adapter.telegram.BotConversations;
import com.dstack.deliverycalc.adapter.telegram.DeliveryBot;
import com.dstack.deliverycalc.application.port.in.CalculateQuoteUseCase;
import com.dstack.deliverycalc.application.port.in.ListCitiesUseCase;
import com.dstack.deliverycalc.application.port.in.ListPricingOptionsUseCase;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

/**
 * Registers the bot as a long-polling consumer. The whole configuration is
 * conditional on a token being present, so local runs, tests and CI start
 * without one — see PLAN.md Phase 11.
 *
 * <p>We wire the library by hand rather than using its Spring Boot starter:
 * that starter's POM targets Boot 3.2 while this application runs Boot 4
 * (ARCHITECTURE.md).
 */
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "app.telegram.bot-token")
class TelegramBotConfig {

    private static final Logger log = LoggerFactory.getLogger(TelegramBotConfig.class);

    private final String botToken;
    private final String courierUsername;
    private TelegramBotsLongPollingApplication application;

    TelegramBotConfig(@Value("${app.telegram.bot-token}") String botToken,
                      @Value("${app.telegram.courier-username}") String courierUsername) {
        this.botToken = botToken;
        this.courierUsername = courierUsername;
    }

    @Bean
    BotConversations botConversations() {
        return new BotConversations();
    }

    @Bean
    TelegramClient telegramClient() {
        return new OkHttpTelegramClient(botToken);
    }

    @Bean
    DeliveryBot deliveryBot(CalculateQuoteUseCase calculateQuote,
                            ListCitiesUseCase listCities,
                            ListPricingOptionsUseCase listPricingOptions,
                            BotConversations conversations,
                            TelegramClient client) {
        return new DeliveryBot(calculateQuote, listCities, listPricingOptions,
                conversations, client, courierUsername);
    }

    @Bean
    TelegramBotsLongPollingApplication telegramBotsApplication(DeliveryBot bot) throws TelegramApiException {
        application = new TelegramBotsLongPollingApplication();
        application.registerBot(botToken, bot);
        log.info("Telegram bot registered; courier hand-off points at @{}", courierUsername);
        return application;
    }

    /** Half-finished drafts of chats that walked away shouldn't accumulate. */
    @Bean
    ConversationJanitor conversationJanitor(BotConversations conversations) {
        return new ConversationJanitor(conversations);
    }

    static class ConversationJanitor {

        private final BotConversations conversations;

        ConversationJanitor(BotConversations conversations) {
            this.conversations = conversations;
        }

        @Scheduled(fixedDelay = 30 * 60 * 1000L)
        void evictIdleConversations() {
            int evicted = conversations.evictIdle();
            if (evicted > 0) {
                log.debug("Dropped {} idle bot conversations", evicted);
            }
        }
    }

    @PreDestroy
    void stop() {
        if (application != null) {
            try {
                application.close();
            } catch (Exception e) {
                log.warn("Failed to stop the Telegram long-polling application", e);
            }
        }
    }
}
