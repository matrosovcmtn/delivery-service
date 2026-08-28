package com.dstack.deliverycalc.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class RouteTariffTest {

    @Test
    void carriesTheFlatFeeForAnOrderedPair() {
        var tariff = new RouteTariff(1, 1, 2, new Money(550000, "RSD"));

        assertThat(tariff.originCityId()).isEqualTo(1);
        assertThat(tariff.destinationCityId()).isEqualTo(2);
        assertThat(tariff.fee().amountMinor()).isEqualTo(550000);
    }

    @Test
    void rejectsASameCityPair() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new RouteTariff(1, 1, 1, new Money(550000, "RSD")))
                .withMessageContaining("two different cities");
    }

    @Test
    void rejectsANegativeFee() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new RouteTariff(1, 1, 2, new Money(-1, "RSD")));
    }
}
