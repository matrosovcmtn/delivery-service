package com.dstack.deliverycalc.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void holdsAmountInMinorUnits() {
        var money = new Money(390000, "RSD");

        assertThat(money.amountMinor()).isEqualTo(390000);
        assertThat(money.currency()).isEqualTo("RSD");
        assertThat(money.isNegative()).isFalse();
    }

    @Test
    void negativeAmountIsAllowedButFlagged() {
        assertThat(new Money(-1, "RSD").isNegative()).isTrue();
    }

    @Test
    void rejectsMissingOrMalformedCurrency() {
        assertThatIllegalArgumentException().isThrownBy(() -> new Money(100, null));
        assertThatIllegalArgumentException().isThrownBy(() -> new Money(100, "rsd"));
        assertThatIllegalArgumentException().isThrownBy(() -> new Money(100, "DINAR"));
    }
}
