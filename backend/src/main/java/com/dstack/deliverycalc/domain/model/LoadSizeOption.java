package com.dstack.deliverycalc.domain.model;

import java.util.Objects;

/**
 * A named load-size tier (the courier estimates by eye — "few items" vs
 * "many items", no kilograms anywhere) and the surcharge it adds.
 */
public record LoadSizeOption(long id, String code, String label, Money surcharge) {

    public LoadSizeOption {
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
