package com.dstack.deliverycalc.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

/** Crew and access options share the same shape and invariants. */
class HandlingOptionsTest {

    @Test
    void createsValidCrewOption() {
        var two = new CrewOption(2, "TWO", "Водитель + грузчик", new Money(100000, "RSD"));

        assertThat(two.code()).isEqualTo("TWO");
        assertThat(two.surcharge().amountMinor()).isEqualTo(100000);
    }

    @Test
    void createsValidAccessOption() {
        var stairs = new AccessOption(2, "STAIRS", "Без лифта, выше 1-го этажа", new Money(50000, "RSD"));

        assertThat(stairs.code()).isEqualTo("STAIRS");
        assertThat(stairs.surcharge().amountMinor()).isEqualTo(50000);
    }

    @Test
    void rejectsBlankCodeOrLabel() {
        var zero = new Money(0, "RSD");

        assertThatIllegalArgumentException().isThrownBy(() -> new CrewOption(1, "", "Водитель", zero));
        assertThatIllegalArgumentException().isThrownBy(() -> new CrewOption(1, "ONE", " ", zero));
        assertThatIllegalArgumentException().isThrownBy(() -> new AccessOption(1, "", "Лифт", zero));
        assertThatIllegalArgumentException().isThrownBy(() -> new AccessOption(1, "ELEVATOR", " ", zero));
    }

    @Test
    void rejectsNegativeSurcharge() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new CrewOption(1, "ONE", "Водитель", new Money(-1, "RSD")));
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new AccessOption(1, "ELEVATOR", "Лифт", new Money(-1, "RSD")));
    }
}
