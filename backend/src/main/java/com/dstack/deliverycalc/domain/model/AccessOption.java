package com.dstack.deliverycalc.domain.model;

import java.util.Objects;

/** Access at the endpoints: elevator/ground floor, or stairs above the first floor. */
public record AccessOption(long id, String code, String label, Money surcharge) {

    public AccessOption {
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
