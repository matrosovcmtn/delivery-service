package com.dstack.deliverycalc.domain.model;

import java.util.Objects;
import java.util.Optional;

/**
 * Pricing for an ordered city pair. An empty destination means same-city
 * delivery within the origin city; an empty per-km rate means the route is
 * flat-priced at {@code baseFee}.
 */
public record RouteTariff(long id,
                          long originCityId,
                          Optional<Long> destinationCityId,
                          Money baseFee,
                          Optional<Money> perKmRate) {

    public RouteTariff {
        Objects.requireNonNull(destinationCityId, "destinationCityId must not be null");
        Objects.requireNonNull(baseFee, "baseFee must not be null");
        Objects.requireNonNull(perKmRate, "perKmRate must not be null");
        if (baseFee.isNegative()) {
            throw new IllegalArgumentException("baseFee must not be negative, got: " + baseFee.amountMinor());
        }
        perKmRate.ifPresent(rate -> {
            if (rate.isNegative()) {
                throw new IllegalArgumentException("perKmRate must not be negative, got: " + rate.amountMinor());
            }
            if (!rate.currency().equals(baseFee.currency())) {
                throw new IllegalArgumentException(
                        "perKmRate currency %s does not match baseFee currency %s"
                                .formatted(rate.currency(), baseFee.currency()));
            }
        });
    }

    public boolean isSameCity() {
        return destinationCityId.isEmpty();
    }
}
