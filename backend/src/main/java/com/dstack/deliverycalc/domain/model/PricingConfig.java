package com.dstack.deliverycalc.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Global parameters that belong to no single route: the road-distance factor
 * (which only feeds the informational distance, never the price), the
 * rounding granularity and the defensive minimum-order floor.
 */
public record PricingConfig(BigDecimal roadDistanceFactor, Money roundingUnit, Money minimumOrder) {

    public PricingConfig {
        Objects.requireNonNull(roadDistanceFactor, "roadDistanceFactor must not be null");
        if (roadDistanceFactor.signum() <= 0) {
            throw new IllegalArgumentException("roadDistanceFactor must be positive, got: " + roadDistanceFactor);
        }
        Objects.requireNonNull(roundingUnit, "roundingUnit must not be null");
        if (roundingUnit.amountMinor() <= 0) {
            throw new IllegalArgumentException("roundingUnit must be positive, got: " + roundingUnit.amountMinor());
        }
        Objects.requireNonNull(minimumOrder, "minimumOrder must not be null");
        if (minimumOrder.isNegative()) {
            throw new IllegalArgumentException("minimumOrder must not be negative, got: "
                    + minimumOrder.amountMinor());
        }
        if (!minimumOrder.currency().equals(roundingUnit.currency())) {
            throw new IllegalArgumentException("all amounts must share one currency, got %s and %s"
                    .formatted(roundingUnit.currency(), minimumOrder.currency()));
        }
    }
}
