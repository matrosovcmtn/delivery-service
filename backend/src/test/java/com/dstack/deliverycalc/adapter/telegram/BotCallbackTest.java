package com.dstack.deliverycalc.adapter.telegram;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BotCallbackTest {

    @Test
    void roundTripsEveryCallbackKind() {
        assertThat(BotCallback.parse(new BotCallback.Route(1, 2).data()))
                .contains(new BotCallback.Route(1, 2));
        assertThat(BotCallback.parse(new BotCallback.Hours(3).data()))
                .contains(new BotCallback.Hours(3));
        assertThat(BotCallback.parse(new BotCallback.Urgency("SAME_DAY").data()))
                .contains(new BotCallback.Urgency("SAME_DAY"));
        assertThat(BotCallback.parse(new BotCallback.Restart().data()))
                .contains(new BotCallback.Restart());
    }

    @Test
    void staysWithinTelegramsCallbackDataLimit() {
        // Telegram rejects callback data over 64 bytes
        assertThat(new BotCallback.Route(999, 999).data().getBytes()).hasSizeLessThan(64);
        assertThat(new BotCallback.Urgency("SAME_DAY").data().getBytes()).hasSizeLessThan(64);
    }

    @Test
    void rejectsUnparseableData() {
        assertThat(BotCallback.parse(null)).isEmpty();
        assertThat(BotCallback.parse("")).isEmpty();
        assertThat(BotCallback.parse("route:1")).isEmpty();
        assertThat(BotCallback.parse("route:one:two")).isEmpty();
        assertThat(BotCallback.parse("hours:many")).isEmpty();
        assertThat(BotCallback.parse("something-else")).isEmpty();
    }
}
