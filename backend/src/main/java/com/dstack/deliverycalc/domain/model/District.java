package com.dstack.deliverycalc.domain.model;

import java.util.Objects;

/**
 * A district of a servable city. The surcharge reflects remoteness from the
 * city centre; a quote takes the max of the origin/destination district
 * surcharges — the harder endpoint prices the trip.
 */
public record District(long id, long cityId, String name, Money surcharge) {

    public District {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("district name must not be blank");
        }
        Objects.requireNonNull(surcharge, "surcharge must not be null");
        if (surcharge.isNegative()) {
            throw new IllegalArgumentException("surcharge must not be negative, got: " + surcharge.amountMinor());
        }
    }
}
