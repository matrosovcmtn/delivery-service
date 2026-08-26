package com.dstack.deliverycalc.domain.model;

import java.util.Objects;

/** Crew choice: the driver-loader alone, or with an extra loader. */
public record CrewOption(long id, String code, String label, Money surcharge) {

    public CrewOption {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("code must not be blank");
        }
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("label must not be blank");
        }
        Objects.requireNonNull(surcharge, "surcharge must not be null");
        if (surcharge.isNegative()) {
            throw new IllegalArgumentException("surcharge must not be negative, got: " + surcharge.amountMinor());
        }
    }
}
