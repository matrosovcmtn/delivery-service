package com.dstack.deliverycalc.adapter.telegram;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

import org.junit.jupiter.api.Test;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;

/**
 * Guards the okhttp/okio version pin in the POM. The bot's own tests never
 * touch the HTTP stack, and the bot is disabled without a token, so a
 * mismatched transitive okio once reached production before failing —
 * constructing the client here exercises those classes without any network.
 */
class TelegramClientClasspathTest {

    @Test
    void theTelegramHttpClientCanBeConstructed() {
        assertThatNoException().isThrownBy(() -> {
            var client = new OkHttpTelegramClient("test-token");
            assertThat(client).isNotNull();
        });
    }
}
