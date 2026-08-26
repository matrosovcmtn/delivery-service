package com.dstack.deliverycalc.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class QuoteTest {

    private static final City BELGRADE = new City(1, "Белград", 44.7866, 20.4489, true);
    private static final LoadSizeOption SMALL =
            new LoadSizeOption(1, "SMALL", "Небольшая посылка", Optional.of("до 10 кг"), new Money(0, "RSD"));
    private static final CrewOption CREW_ONE = new CrewOption(1, "ONE", "Водитель-грузчик", new Money(0, "RSD"));
    private static final AccessOption ELEVATOR = new AccessOption(1, "ELEVATOR", "Лифт есть", new Money(0, "RSD"));
    private static final UrgencyOption STANDARD =
            new UrgencyOption(1, "STANDARD", "Обычная", Optional.empty(), Optional.empty());

    @Test
    void acceptsBreakdownThatSumsToTheTotal() {
        var quote = quote(
                List.of(new QuoteLine(QuoteLineType.ROUTE_BASE, new Money(390000, "RSD")),
                        new QuoteLine(QuoteLineType.LOAD_SIZE, new Money(0, "RSD"))),
                new Money(390000, "RSD"));

        assertThat(quote.total().amountMinor()).isEqualTo(390000);
    }

    @Test
    void rejectsBreakdownThatDoesNotSumToTheTotal() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                quote(List.of(new QuoteLine(QuoteLineType.ROUTE_BASE, new Money(100, "RSD"))),
                        new Money(390000, "RSD")));
    }

    @Test
    void rejectsEmptyBreakdown() {
        assertThatIllegalArgumentException().isThrownBy(() -> quote(List.of(), new Money(0, "RSD")));
    }

    @Test
    void rejectsBreakdownLineInAnotherCurrency() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                quote(List.of(new QuoteLine(QuoteLineType.ROUTE_BASE, new Money(390000, "EUR"))),
                        new Money(390000, "RSD")));
    }

    private static Quote quote(List<QuoteLine> breakdown, Money total) {
        return new Quote(BELGRADE, BELGRADE, Optional.empty(), Optional.empty(), Optional.empty(),
                SMALL, CREW_ONE, ELEVATOR, STANDARD, breakdown, total);
    }
}
