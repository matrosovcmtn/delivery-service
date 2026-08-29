package com.dstack.deliverycalc.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.dstack.deliverycalc.TestcontainersConfiguration;
import com.dstack.deliverycalc.adapter.telegram.DeliveryBot;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;

/**
 * The bot must stay off without a token, otherwise local runs, tests and CI
 * would try to long-poll Telegram (PLAN.md Phase 11).
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class BotDisabledWithoutTokenTest {

    @org.springframework.beans.factory.annotation.Autowired
    private ApplicationContext context;

    @Test
    void noBotIsRegisteredWhenNoTokenIsConfigured() {
        assertThat(context.getEnvironment().getProperty("app.telegram.bot-token")).isNull();
        assertThat(context.getBeanNamesForType(DeliveryBot.class)).isEmpty();
    }
}
