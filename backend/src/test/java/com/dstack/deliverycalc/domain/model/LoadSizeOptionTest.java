package com.dstack.deliverycalc.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class LoadSizeOptionTest {

    @Test
    void createsValidOption() {
        var heavy = new LoadSizeOption(2, "HEAVY", "Много вещей", new Money(30000, "RSD"));

        assertThat(heavy.code()).isEqualTo("HEAVY");
        assertThat(heavy.surcharge().amountMinor()).isEqualTo(30000);
    }

    @Test
    void rejectsBlankCodeOrLabel() {
        var zero = new Money(0, "RSD");

        assertThatIllegalArgumentException().isThrownBy(() -> new LoadSizeOption(1, " ", "Мало вещей", zero));
        assertThatIllegalArgumentException().isThrownBy(() -> new LoadSizeOption(1, "LIGHT", "", zero));
    }

    @Test
    void rejectsNegativeSurcharge() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new LoadSizeOption(1, "LIGHT", "Мало вещей", new Money(-100, "RSD")));
    }
}
