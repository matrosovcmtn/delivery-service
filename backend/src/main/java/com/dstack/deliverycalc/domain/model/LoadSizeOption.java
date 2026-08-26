package com.dstack.deliverycalc.domain.model;

import java.util.Objects;
import java.util.Optional;

/**
 * A load-size category the client picks by its kg/dimension range (the
 * courier still never weighs anything — the ranges are self-service
 * brackets). The description carries the human-readable range.
 */
public record LoadSizeOption(long id, String code, String label, Optional<String> description, Money surcharge) {

    public LoadSizeOption {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("code must not be blank");
        }
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("label must not be blank");
        }
        Objects.requireNonNull(description, "description must not be null");
        Objects.requireNonNull(surcharge, "surcharge must not be null");
        if (surcharge.isNegative()) {
            throw new IllegalArgumentException("surcharge must not be negative, got: " + surcharge.amountMinor());
        }
    }
}
