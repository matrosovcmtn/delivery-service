package com.dstack.deliverycalc.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

class QuoteTest {

    private static final City BELGRADE = new City(1, "Белград", 44.7866, 20.4489, true);
    private static final UrgencyOption STANDARD =
            new UrgencyOption(1, "STANDARD", "Обычная", Optional.empty(), Optional.empty());

    @Test
    void acceptsBreakdownThatSumsToTheTotal() {
        var quote = quote(
                List.of(new QuoteLine(QuoteLineType.HOURLY_WORK, new Money(400000, "RSD")),
                        new QuoteLine(QuoteLineType.URGENCY, new Money(50000, "RSD"))),
                new Money(450000, "RSD"));

        assertThat(quote.total().amountMinor()).isEqualTo(450000);
        assertThat(quote.isSameCity()).isTrue();
    }

    @Test
    void rejectsBreakdownThatDoesNotSumToTheTotal() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                quote(List.of(new QuoteLine(QuoteLineType.HOURLY_WORK, new Money(100, "RSD"))),
                        new Money(400000, "RSD")));
    }

    @Test
    void rejectsEmptyBreakdown() {
        assertThatIllegalArgumentException().isThrownBy(() -> quote(List.of(), new Money(0, "RSD")));
    }

    @Test
    void rejectsBreakdownLineInAnotherCurrency() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                quote(List.of(new QuoteLine(QuoteLineType.HOURLY_WORK, new Money(400000, "EUR"))),
                        new Money(400000, "RSD")));
    }

    private static Quote quote(List<QuoteLine> breakdown, Money total) {
        return new Quote(BELGRADE, BELGRADE, OptionalInt.of(2), Optional.empty(),
                STANDARD, breakdown, total);
    }
}
