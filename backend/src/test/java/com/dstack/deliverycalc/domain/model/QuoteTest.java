package com.dstack.deliverycalc.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class QuoteTest {

    private static final City BELGRADE = new City(1, "Белград", 44.7866, 20.4489, true);
    private static final LoadSizeOption LIGHT = new LoadSizeOption(1, "LIGHT", "Мало вещей", new Money(0, "RSD"));
    private static final UrgencyOption STANDARD =
            new UrgencyOption(1, "STANDARD", "Обычная", Optional.empty(), Optional.empty());

    @Test
    void acceptsBreakdownThatSumsToTheTotal() {
        var quote = new Quote(BELGRADE, BELGRADE, Optional.empty(), LIGHT, STANDARD,
                List.of(new QuoteLine(QuoteLineType.ROUTE_BASE, new Money(390000, "RSD")),
                        new QuoteLine(QuoteLineType.LOAD_SIZE, new Money(0, "RSD"))),
                new Money(390000, "RSD"));

        assertThat(quote.total().amountMinor()).isEqualTo(390000);
    }

    @Test
    void rejectsBreakdownThatDoesNotSumToTheTotal() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                new Quote(BELGRADE, BELGRADE, Optional.empty(), LIGHT, STANDARD,
                        List.of(new QuoteLine(QuoteLineType.ROUTE_BASE, new Money(100, "RSD"))),
                        new Money(390000, "RSD")));
    }

    @Test
    void rejectsEmptyBreakdown() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                new Quote(BELGRADE, BELGRADE, Optional.empty(), LIGHT, STANDARD,
                        List.of(), new Money(0, "RSD")));
    }

    @Test
    void rejectsBreakdownLineInAnotherCurrency() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                new Quote(BELGRADE, BELGRADE, Optional.empty(), LIGHT, STANDARD,
                        List.of(new QuoteLine(QuoteLineType.ROUTE_BASE, new Money(390000, "EUR"))),
                        new Money(390000, "RSD")));
    }
}
