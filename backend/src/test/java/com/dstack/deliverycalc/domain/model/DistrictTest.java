package com.dstack.deliverycalc.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class DistrictTest {

    @Test
    void createsValidDistrict() {
        var grocka = new District(13, 1, "Гроцка", new Money(110000, "RSD"));

        assertThat(grocka.cityId()).isEqualTo(1);
        assertThat(grocka.surcharge().amountMinor()).isEqualTo(110000);
    }

    @Test
    void rejectsBlankName() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new District(1, 1, " ", new Money(0, "RSD")));
    }

    @Test
    void rejectsNegativeSurcharge() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new District(1, 1, "Врачар", new Money(-1, "RSD")));
    }
}
