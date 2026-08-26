package com.dstack.deliverycalc.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class LoadSizeOptionTest {

    @Test
    void createsValidOption() {
        var medium = new LoadSizeOption(2, "MEDIUM", "Средний груз",
                Optional.of("10–50 кг · до 80×60×50 см"), new Money(30000, "RSD"));

        assertThat(medium.code()).isEqualTo("MEDIUM");
        assertThat(medium.description()).contains("10–50 кг · до 80×60×50 см");
        assertThat(medium.surcharge().amountMinor()).isEqualTo(30000);
    }

    @Test
    void descriptionIsOptional() {
        var option = new LoadSizeOption(1, "SMALL", "Небольшая посылка", Optional.empty(), new Money(0, "RSD"));

        assertThat(option.description()).isEmpty();
    }

    @Test
    void rejectsBlankCodeOrLabel() {
        var zero = new Money(0, "RSD");

        assertThatIllegalArgumentException()
                .isThrownBy(() -> new LoadSizeOption(1, " ", "Небольшая посылка", Optional.empty(), zero));
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new LoadSizeOption(1, "SMALL", "", Optional.empty(), zero));
    }

    @Test
    void rejectsNegativeSurcharge() {
        assertThatIllegalArgumentException().isThrownBy(() -> new LoadSizeOption(1, "SMALL",
                "Небольшая посылка", Optional.empty(), new Money(-100, "RSD")));
    }
}
