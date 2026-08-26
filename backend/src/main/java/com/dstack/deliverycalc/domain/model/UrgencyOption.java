package com.dstack.deliverycalc.domain.model;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;

/**
 * A named urgency level. It may raise the price via a subtotal multiplier, a
 * flat surcharge, both, or neither (the no-op standard option).
 */
public record UrgencyOption(long id,
                            String code,
                            String label,
                            Optional<BigDecimal> multiplier,
                            Optional<Money> flatSurcharge) {

    public UrgencyOption {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("code must not be blank");
        }
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("label must not be blank");
        }
        Objects.requireNonNull(multiplier, "multiplier must not be null");
        Objects.requireNonNull(flatSurcharge, "flatSurcharge must not be null");
        multiplier.ifPresent(m -> {
            if (m.signum() <= 0) {
                throw new IllegalArgumentException("multiplier must be positive, got: " + m);
            }
        });
        flatSurcharge.ifPresent(s -> {
            if (s.isNegative()) {
                throw new IllegalArgumentException("flatSurcharge must not be negative, got: " + s.amountMinor());
            }
        });
    }
}
