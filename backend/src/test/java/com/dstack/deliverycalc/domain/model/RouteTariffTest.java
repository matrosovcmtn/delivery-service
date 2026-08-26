package com.dstack.deliverycalc.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class RouteTariffTest {

    private static final Money RSD_3900 = new Money(390000, "RSD");

    @Test
    void sameCityTariffHasNoDestination() {
        var tariff = new RouteTariff(1, 1, Optional.empty(), RSD_3900, Optional.empty());

        assertThat(tariff.isSameCity()).isTrue();
    }

    @Test
    void intercityTariffKeepsDestinationAndRate() {
        var tariff = new RouteTariff(1, 1, Optional.of(2L), RSD_3900, Optional.of(new Money(2200, "RSD")));

        assertThat(tariff.isSameCity()).isFalse();
        assertThat(tariff.perKmRate()).contains(new Money(2200, "RSD"));
    }

    @Test
    void rejectsNegativeBaseFee() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new RouteTariff(1, 1, Optional.empty(), new Money(-1, "RSD"), Optional.empty()));
    }

    @Test
    void rejectsNegativePerKmRate() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new RouteTariff(1, 1, Optional.of(2L), RSD_3900, Optional.of(new Money(-1, "RSD"))));
    }

    @Test
    void rejectsPerKmRateInDifferentCurrency() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new RouteTariff(1, 1, Optional.of(2L), RSD_3900, Optional.of(new Money(22, "EUR"))));
    }
}
