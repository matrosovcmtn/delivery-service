package com.dstack.deliverycalc.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class HourlyRateTest {

    private static final HourlyRate RATE = new HourlyRate(1, new Money(200000, "RSD"), 2);

    @Test
    void multipliesTheRateByTheHours() {
        assertThat(RATE.totalFor(2)).isEqualTo(new Money(400000, "RSD"));
        assertThat(RATE.totalFor(5)).isEqualTo(new Money(1000000, "RSD"));
    }

    @Test
    void refusesToPriceFewerHoursThanTheMinimum() {
        assertThatIllegalArgumentException().isThrownBy(() -> RATE.totalFor(1))
                .withMessageContaining("below the minimum");
    }

    @Test
    void rejectsANonPositiveRateOrMinimum() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new HourlyRate(1, new Money(0, "RSD"), 2));
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new HourlyRate(1, new Money(200000, "RSD"), 0));
    }
}
