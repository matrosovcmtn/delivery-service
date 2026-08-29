package com.dstack.deliverycalc.adapter.telegram;

import java.util.Optional;

/**
 * The payload carried by an inline button. Telegram caps callback data at 64
 * bytes, so it stays a short prefixed string rather than JSON.
 */
public sealed interface BotCallback {

    String START_QUOTE = "start";

    /** The user picked a route: origin and destination city ids. */
    record Route(long originCityId, long destinationCityId) implements BotCallback {
        @Override
        public String data() {
            return "route:%d:%d".formatted(originCityId, destinationCityId);
        }
    }

    /** The user picked how many hours they need (same-city routes only). */
    record Hours(int hours) implements BotCallback {
        @Override
        public String data() {
            return "hours:" + hours;
        }
    }

    /** The user picked an urgency — the last tap before the quote. */
    record Urgency(String code) implements BotCallback {
        @Override
        public String data() {
            return "urgency:" + code;
        }
    }

    /** The user asked to start over. */
    record Restart() implements BotCallback {
        @Override
        public String data() {
            return START_QUOTE;
        }
    }

    String data();

    static Optional<BotCallback> parse(String data) {
        if (data == null) {
            return Optional.empty();
        }
        if (data.equals(START_QUOTE)) {
            return Optional.of(new Restart());
        }
        String[] parts = data.split(":");
        try {
            return switch (parts[0]) {
                case "route" -> parts.length == 3
                        ? Optional.of(new Route(Long.parseLong(parts[1]), Long.parseLong(parts[2])))
                        : Optional.empty();
                case "hours" -> parts.length == 2
                        ? Optional.of(new Hours(Integer.parseInt(parts[1])))
                        : Optional.empty();
                case "urgency" -> parts.length == 2
                        ? Optional.of(new Urgency(parts[1]))
                        : Optional.empty();
                default -> Optional.empty();
            };
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
}
