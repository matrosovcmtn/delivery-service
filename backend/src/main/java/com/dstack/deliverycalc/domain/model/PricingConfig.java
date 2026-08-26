package com.dstack.deliverycalc.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Global pricing parameters: the generic distance formula used when no
 * {@link RouteTariff} matches a route, the rounding granularity and the
 * minimum order floor. All amounts share one currency.
 */
public record PricingConfig(BigDecimal roadDistanceFactor,
                            Money genericBaseFee,
                            Money genericPerKmRate,
                            Money roundingUnit,
                            Money minimumOrder) {

    public PricingConfig {
        Objects.requireNonNull(roadDistanceFactor, "roadDistanceFactor must not be null");
        if (roadDistanceFactor.signum() <= 0) {
            throw new IllegalArgumentException("roadDistanceFactor must be positive, got: " + roadDistanceFactor);
        }
        requireNonNegative(genericBaseFee, "genericBaseFee");
        requireNonNegative(genericPerKmRate, "genericPerKmRate");
        Objects.requireNonNull(roundingUnit, "roundingUnit must not be null");
        if (roundingUnit.amountMinor() <= 0) {
            throw new IllegalArgumentException("roundingUnit must be positive, got: " + roundingUnit.amountMinor());
        }
        requireNonNegative(minimumOrder, "minimumOrder");

        String currency = genericBaseFee.currency();
        for (Money amount : new Money[] {genericPerKmRate, roundingUnit, minimumOrder}) {
            if (!amount.currency().equals(currency)) {
                throw new IllegalArgumentException(
                        "all amounts must share one currency, got %s and %s".formatted(currency, amount.currency()));
            }
        }
    }

    private static void requireNonNegative(Money amount, String field) {
        Objects.requireNonNull(amount, field + " must not be null");
        if (amount.isNegative()) {
            throw new IllegalArgumentException(field + " must not be negative, got: " + amount.amountMinor());
        }
    }
}
