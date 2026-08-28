package com.dstack.deliverycalc.domain.model;

import java.util.Objects;

/**
 * In-city pricing: what an hour of the courier's time costs and the shortest
 * job he takes. The client states the hours — the service never estimates
 * them (SPEC §3).
 */
public record HourlyRate(long id, Money ratePerHour, int minimumHours) {

    public HourlyRate {
        Objects.requireNonNull(ratePerHour, "ratePerHour must not be null");
        if (ratePerHour.amountMinor() <= 0) {
            throw new IllegalArgumentException("ratePerHour must be positive, got: " + ratePerHour.amountMinor());
        }
        if (minimumHours <= 0) {
            throw new IllegalArgumentException("minimumHours must be positive, got: " + minimumHours);
        }
    }

    /** The price of {@code hours} of work; the caller must have validated the minimum. */
    public Money totalFor(int hours) {
        if (hours < minimumHours) {
            throw new IllegalArgumentException(
                    "hours %d is below the minimum %d".formatted(hours, minimumHours));
        }
        return new Money(ratePerHour.amountMinor() * hours, ratePerHour.currency());
    }
}
