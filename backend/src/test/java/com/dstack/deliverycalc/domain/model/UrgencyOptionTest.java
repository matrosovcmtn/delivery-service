package com.dstack.deliverycalc.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class UrgencyOptionTest {

    @Test
    void standardOptionMayHaveNoEffect() {
        var standard = new UrgencyOption(1, "STANDARD", "Обычная · 1–2 дня", Optional.empty(), Optional.empty());

        assertThat(standard.multiplier()).isEmpty();
        assertThat(standard.flatSurcharge()).isEmpty();
    }

    @Test
    void createsMultiplierOption() {
        var sameDay = new UrgencyOption(2, "SAME_DAY", "Срочная · сегодня",
                Optional.of(new BigDecimal("1.5")), Optional.empty());

        assertThat(sameDay.multiplier()).contains(new BigDecimal("1.5"));
    }

    @Test
    void rejectsNonPositiveMultiplier() {
        assertThatIllegalArgumentException().isThrownBy(() -> new UrgencyOption(1, "SAME_DAY", "Срочная",
                Optional.of(BigDecimal.ZERO), Optional.empty()));
        assertThatIllegalArgumentException().isThrownBy(() -> new UrgencyOption(1, "SAME_DAY", "Срочная",
                Optional.of(new BigDecimal("-1")), Optional.empty()));
    }

    @Test
    void rejectsNegativeFlatSurcharge() {
        assertThatIllegalArgumentException().isThrownBy(() -> new UrgencyOption(1, "SAME_DAY", "Срочная",
                Optional.empty(), Optional.of(new Money(-1, "RSD"))));
    }

    @Test
    void rejectsBlankCode() {
        assertThatIllegalArgumentException().isThrownBy(() -> new UrgencyOption(1, "", "Срочная",
                Optional.empty(), Optional.empty()));
    }
}
