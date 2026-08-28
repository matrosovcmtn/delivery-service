package com.dstack.deliverycalc.domain.model;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * A computed price quote with its full breakdown. Never persisted. The
 * breakdown is guaranteed to sum exactly to the total, so the frontend can
 * render it as an explanation of the price without reconciling anything.
 * Hours are present for same-city quotes, distance for intercity ones —
 * exactly one of the two branches priced the job.
 */
public record Quote(City origin,
                    City destination,
                    OptionalInt estimatedHours,
                    Optional<Long> distanceKm,
                    UrgencyOption urgency,
                    List<QuoteLine> breakdown,
                    Money total) {

    public Quote {
        Objects.requireNonNull(origin, "origin must not be null");
        Objects.requireNonNull(destination, "destination must not be null");
        Objects.requireNonNull(estimatedHours, "estimatedHours must not be null");
        Objects.requireNonNull(distanceKm, "distanceKm must not be null");
        Objects.requireNonNull(urgency, "urgency must not be null");
        Objects.requireNonNull(total, "total must not be null");
        breakdown = List.copyOf(breakdown);
        if (breakdown.isEmpty()) {
            throw new IllegalArgumentException("breakdown must not be empty");
        }
        long sum = 0;
        for (QuoteLine line : breakdown) {
            if (!line.amount().currency().equals(total.currency())) {
                throw new IllegalArgumentException(
                        "breakdown line currency %s does not match total currency %s"
                                .formatted(line.amount().currency(), total.currency()));
            }
            sum += line.amount().amountMinor();
        }
        if (sum != total.amountMinor()) {
            throw new IllegalArgumentException(
                    "breakdown sums to %d but total is %d".formatted(sum, total.amountMinor()));
        }
    }

    public boolean isSameCity() {
        return origin.id() == destination.id();
    }
}
