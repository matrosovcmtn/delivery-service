package com.dstack.deliverycalc.adapter.telegram;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Which step of the button flow each chat is on. Ephemeral by design: this
 * is UI state, not a lead — the MVP stores nothing about a quote (SPEC §7),
 * so it lives in memory and is forgotten on restart.
 */
public class BotConversations {

    /** A chat that has gone quiet for this long is abandoned; its half-built draft is dropped. */
    private static final Duration IDLE_TIMEOUT = Duration.ofHours(2);

    private final Map<Long, Draft> drafts = new ConcurrentHashMap<>();

    /** A quote being assembled tap by tap. */
    public record Draft(long originCityId, long destinationCityId, OptionalInt hours, Instant touchedAt) {

        public boolean isSameCity() {
            return originCityId == destinationCityId;
        }

        Draft touch() {
            return new Draft(originCityId, destinationCityId, hours, Instant.now());
        }
    }

    public void startRoute(long chatId, long originCityId, long destinationCityId) {
        drafts.put(chatId, new Draft(originCityId, destinationCityId, OptionalInt.empty(), Instant.now()));
    }

    /** Records the chosen hours; empty if the chat has no live draft. */
    public Optional<Draft> setHours(long chatId, int hours) {
        return Optional.ofNullable(drafts.computeIfPresent(chatId, (id, draft) ->
                new Draft(draft.originCityId(), draft.destinationCityId(), OptionalInt.of(hours), Instant.now())));
    }

    public Optional<Draft> find(long chatId) {
        return Optional.ofNullable(drafts.computeIfPresent(chatId, (id, draft) -> draft.touch()));
    }

    public void clear(long chatId) {
        drafts.remove(chatId);
    }

    /** Drops drafts nobody came back to. Called on a schedule so memory can't creep. */
    public int evictIdle() {
        Instant cutoff = Instant.now().minus(IDLE_TIMEOUT);
        int before = drafts.size();
        drafts.values().removeIf(draft -> draft.touchedAt().isBefore(cutoff));
        return before - drafts.size();
    }

    public int size() {
        return drafts.size();
    }
}
