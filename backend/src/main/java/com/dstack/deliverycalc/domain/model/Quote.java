package com.dstack.deliverycalc.domain.model;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * A computed price quote with its full breakdown. Never persisted. The
 * breakdown is guaranteed to sum exactly to the total — the frontend can
 * render it as an explanation of the price without reconciling anything.
 * Distance is present only for intercity routes; districts only when the
 * client selected them.
 */
public record Quote(City origin,
                    City destination,
                    Optional<District> originDistrict,
                    Optional<District> destinationDistrict,
                    Optional<Long> distanceKm,
                    LoadSizeOption loadSize,
                    CrewOption crew,
                    AccessOption access,
                    UrgencyOption urgency,
                    List<QuoteLine> breakdown,
                    Money total) {

    public Quote {
        Objects.requireNonNull(origin, "origin must not be null");
        Objects.requireNonNull(destination, "destination must not be null");
        Objects.requireNonNull(originDistrict, "originDistrict must not be null");
        Objects.requireNonNull(destinationDistrict, "destinationDistrict must not be null");
        Objects.requireNonNull(distanceKm, "distanceKm must not be null");
        Objects.requireNonNull(loadSize, "loadSize must not be null");
        Objects.requireNonNull(crew, "crew must not be null");
        Objects.requireNonNull(access, "access must not be null");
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
}
