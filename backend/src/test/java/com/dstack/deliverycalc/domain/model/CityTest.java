package com.dstack.deliverycalc.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class CityTest {

    @Test
    void createsValidCity() {
        var belgrade = new City(1, "Белград", 44.7866, 20.4489, true);

        assertThat(belgrade.name()).isEqualTo("Белград");
        assertThat(belgrade.active()).isTrue();
    }

    @Test
    void rejectsBlankName() {
        assertThatIllegalArgumentException().isThrownBy(() -> new City(1, null, 44.7, 20.4, true));
        assertThatIllegalArgumentException().isThrownBy(() -> new City(1, "  ", 44.7, 20.4, true));
    }

    @Test
    void rejectsCoordinatesOutOfRange() {
        assertThatIllegalArgumentException().isThrownBy(() -> new City(1, "Белград", 90.1, 20.4, true));
        assertThatIllegalArgumentException().isThrownBy(() -> new City(1, "Белград", -90.1, 20.4, true));
        assertThatIllegalArgumentException().isThrownBy(() -> new City(1, "Белград", 44.7, 180.1, true));
        assertThatIllegalArgumentException().isThrownBy(() -> new City(1, "Белград", 44.7, -180.1, true));
    }
}
