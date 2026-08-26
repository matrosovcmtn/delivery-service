package com.dstack.deliverycalc.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PricingConfigTest {

    private static final BigDecimal FACTOR = new BigDecimal("1.3");

    @Test
    void createsValidConfig() {
        var config = new PricingConfig(FACTOR,
                new Money(70000, "RSD"), new Money(2200, "RSD"),
                new Money(5000, "RSD"), new Money(390000, "RSD"));

        assertThat(config.minimumOrder().amountMinor()).isEqualTo(390000);
    }

    @Test
    void rejectsNonPositiveRoadDistanceFactor() {
        assertThatIllegalArgumentException().isThrownBy(() -> new PricingConfig(BigDecimal.ZERO,
                new Money(70000, "RSD"), new Money(2200, "RSD"),
                new Money(5000, "RSD"), new Money(390000, "RSD")));
    }

    @Test
    void rejectsNonPositiveRoundingUnit() {
        assertThatIllegalArgumentException().isThrownBy(() -> new PricingConfig(FACTOR,
                new Money(70000, "RSD"), new Money(2200, "RSD"),
                new Money(0, "RSD"), new Money(390000, "RSD")));
    }

    @Test
    void rejectsNegativeAmounts() {
        assertThatIllegalArgumentException().isThrownBy(() -> new PricingConfig(FACTOR,
                new Money(-1, "RSD"), new Money(2200, "RSD"),
                new Money(5000, "RSD"), new Money(390000, "RSD")));
        assertThatIllegalArgumentException().isThrownBy(() -> new PricingConfig(FACTOR,
                new Money(70000, "RSD"), new Money(-1, "RSD"),
                new Money(5000, "RSD"), new Money(390000, "RSD")));
        assertThatIllegalArgumentException().isThrownBy(() -> new PricingConfig(FACTOR,
                new Money(70000, "RSD"), new Money(2200, "RSD"),
                new Money(5000, "RSD"), new Money(-1, "RSD")));
    }

    @Test
    void rejectsMixedCurrencies() {
        assertThatIllegalArgumentException().isThrownBy(() -> new PricingConfig(FACTOR,
                new Money(70000, "RSD"), new Money(2200, "EUR"),
                new Money(5000, "RSD"), new Money(390000, "RSD")));
    }
}
