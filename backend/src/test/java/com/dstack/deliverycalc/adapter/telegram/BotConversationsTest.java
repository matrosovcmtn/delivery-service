package com.dstack.deliverycalc.adapter.telegram;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BotConversationsTest {

    private final BotConversations conversations = new BotConversations();

    @Test
    void remembersTheRouteTheChatPicked() {
        conversations.startRoute(42, 1, 2);

        var draft = conversations.find(42).orElseThrow();
        assertThat(draft.originCityId()).isEqualTo(1);
        assertThat(draft.destinationCityId()).isEqualTo(2);
        assertThat(draft.isSameCity()).isFalse();
        assertThat(draft.hours()).isEmpty();
    }

    @Test
    void marksASameCityRoute() {
        conversations.startRoute(42, 1, 1);

        assertThat(conversations.find(42).orElseThrow().isSameCity()).isTrue();
    }

    @Test
    void addsHoursToALiveDraft() {
        conversations.startRoute(42, 1, 1);

        assertThat(conversations.setHours(42, 3)).isPresent();
        assertThat(conversations.find(42).orElseThrow().hours()).hasValue(3);
    }

    @Test
    void refusesHoursForAChatWithNoDraft() {
        assertThat(conversations.setHours(99, 3)).isEmpty();
    }

    @Test
    void keepsChatsIndependent() {
        conversations.startRoute(1, 1, 1);
        conversations.startRoute(2, 1, 2);

        assertThat(conversations.find(1).orElseThrow().isSameCity()).isTrue();
        assertThat(conversations.find(2).orElseThrow().isSameCity()).isFalse();
    }

    @Test
    void forgetsAFinishedConversation() {
        conversations.startRoute(42, 1, 1);

        conversations.clear(42);

        assertThat(conversations.find(42)).isEmpty();
    }

    @Test
    void keepsFreshDraftsWhenEvictingIdleOnes() {
        conversations.startRoute(42, 1, 1);

        assertThat(conversations.evictIdle()).isZero();
        assertThat(conversations.size()).isEqualTo(1);
    }
}
