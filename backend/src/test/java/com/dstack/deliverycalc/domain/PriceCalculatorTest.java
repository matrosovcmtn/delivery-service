package com.dstack.deliverycalc.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import com.dstack.deliverycalc.domain.model.City;
import com.dstack.deliverycalc.domain.model.HourlyRate;
import com.dstack.deliverycalc.domain.model.Money;
import com.dstack.deliverycalc.domain.model.PricingConfig;
import com.dstack.deliverycalc.domain.model.Quote;
import com.dstack.deliverycalc.domain.model.QuoteLineType;
import com.dstack.deliverycalc.domain.model.RouteTariff;
import com.dstack.deliverycalc.domain.model.UrgencyOption;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * The pricing rules from SPEC §3. Amounts are minor units (para): in-city
 * work is 2 000 RSD/hour with a 2-hour minimum, Belgrade↔Novi Sad is a flat
 * 5 500 RSD, same-day adds 500 RSD, totals round to 50 RSD and are floored at
 * 4 000 RSD.
 */
class PriceCalculatorTest {

    private static final City BELGRADE = new City(1, "Белград", 44.7866, 20.4489, true);
    private static final City NOVI_SAD = new City(2, "Нови-Сад", 45.2671, 19.8335, true);

    private static final PricingConfig CONFIG =
            new PricingConfig(new BigDecimal("1.3"), rsd(5000), rsd(400000));

    private static final HourlyRate RATE = new HourlyRate(1, rsd(200000), 2);
    private static final RouteTariff BELGRADE_TO_NOVI_SAD = new RouteTariff(1, 1, 2, rsd(550000));

    private static final UrgencyOption STANDARD =
            new UrgencyOption(1, "STANDARD", "Обычная", Optional.empty(), Optional.empty());
    private static final UrgencyOption SAME_DAY = new UrgencyOption(2, "SAME_DAY", "Срочная",
            Optional.empty(), Optional.of(rsd(50000)));

    private final PriceCalculator calculator = new PriceCalculator();

    // --- in-city: hourly ---

    @Test
    void inCityAtTheMinimumHoursCostsTheMinimumJob() {
        Quote quote = hourly(2, STANDARD);

        assertThat(quote.total()).isEqualTo(rsd(400000));
        assertThat(quote.breakdown()).extracting(l -> l.type()).containsExactly(QuoteLineType.HOURLY_WORK);
        assertThat(amountOf(quote, QuoteLineType.HOURLY_WORK)).isEqualTo(400000);
    }

    @Test
    void inCityAboveTheMinimumScalesWithHours() {
        assertThat(hourly(3, STANDARD).total()).isEqualTo(rsd(600000));
        assertThat(hourly(8, STANDARD).total()).isEqualTo(rsd(1600000));
    }

    @Test
    void inCityQuoteReportsItsHoursAndNoDistance() {
        Quote quote = hourly(5, STANDARD);

        assertThat(quote.estimatedHours()).hasValue(5);
        assertThat(quote.distanceKm()).isEmpty();
        assertThat(quote.isSameCity()).isTrue();
    }

    @Test
    void inCityBelowTheMinimumIsRejected() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> PricingInput.hourly(BELGRADE, RATE, 1, STANDARD, CONFIG))
                .withMessageContaining("below the minimum");
    }

    // --- intercity: flat tariff ---

    @Test
    void intercityUsesTheSeededTariff() {
        Quote quote = intercity(94, STANDARD);

        assertThat(quote.total()).isEqualTo(rsd(550000));
        assertThat(quote.breakdown()).extracting(l -> l.type()).containsExactly(QuoteLineType.ROUTE_FEE);
    }

    @Test
    void intercityQuoteReportsDistanceButNeverPricesIt() {
        Quote near = intercity(10, STANDARD);
        Quote far = intercity(400, STANDARD);

        assertThat(near.distanceKm()).contains(10L);
        assertThat(far.distanceKm()).contains(400L);
        assertThat(near.total()).isEqualTo(far.total());
        assertThat(far.estimatedHours()).isEmpty();
    }

    @Test
    void intercityRejectsASameCityPair() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                PricingInput.intercity(BELGRADE, BELGRADE, BELGRADE_TO_NOVI_SAD, 0, STANDARD, CONFIG));
    }

    @Test
    void intercityRejectsNegativeDistance() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                PricingInput.intercity(BELGRADE, NOVI_SAD, BELGRADE_TO_NOVI_SAD, -1, STANDARD, CONFIG));
    }

    // --- urgency ---

    @Test
    void sameDayAddsItsFlatSurchargeToHourlyWork() {
        Quote quote = hourly(2, SAME_DAY);

        assertThat(amountOf(quote, QuoteLineType.URGENCY)).isEqualTo(50000);
        assertThat(quote.total()).isEqualTo(rsd(450000));
    }

    @Test
    void sameDayAddsItsFlatSurchargeToAnIntercityFee() {
        Quote quote = intercity(94, SAME_DAY);

        assertThat(quote.total()).isEqualTo(rsd(600000));
    }

    @Test
    void standardUrgencyAddsNoLine() {
        assertThat(lineOf(hourly(2, STANDARD), QuoteLineType.URGENCY)).isEmpty();
    }

    @Test
    void aMultiplierUrgencyStillWorksAndScalesTheBase() {
        var multiplied = new UrgencyOption(3, "SAME_DAY", "Срочная",
                Optional.of(new BigDecimal("1.5")), Optional.empty());

        Quote quote = hourly(2, multiplied);

        assertThat(amountOf(quote, QuoteLineType.URGENCY)).isEqualTo(200000);
        assertThat(quote.total()).isEqualTo(rsd(600000));
    }

    @Test
    void multiplierResultRoundsHalfUpToWholeMinorUnits() {
        var oddRate = new HourlyRate(2, rsd(33333), 1);
        var multiplied = new UrgencyOption(3, "SAME_DAY", "Срочная",
                Optional.of(new BigDecimal("1.5")), Optional.empty());
        var noRoundingNoMinimum = new PricingConfig(new BigDecimal("1.3"), rsd(1), rsd(0));

        // 33 333 × 1.5 = 49 999.5 → 50 000
        Quote quote = calculator.calculate(
                PricingInput.hourly(BELGRADE, oddRate, 1, multiplied, noRoundingNoMinimum));

        assertThat(quote.total()).isEqualTo(rsd(50000));
    }

    // --- rounding and the defensive minimum ---

    @Test
    void totalRoundsToTheNearestUnitWithAnExplicitAdjustmentLine() {
        var oddTariff = new RouteTariff(2, 1, 2, rsd(552200));

        Quote quote = calculator.calculate(
                PricingInput.intercity(BELGRADE, NOVI_SAD, oddTariff, 94, STANDARD, CONFIG));

        assertThat(amountOf(quote, QuoteLineType.ROUNDING)).isEqualTo(-2200);
        assertThat(quote.total()).isEqualTo(rsd(550000));
    }

    @Test
    void noRoundingLineWhenTotalAlreadyOnTheUnit() {
        assertThat(lineOf(hourly(2, STANDARD), QuoteLineType.ROUNDING)).isEmpty();
    }

    @Test
    void aBelowMinimumTotalIsToppedUpWithAnExplicitLine() {
        var cheapTariff = new RouteTariff(3, 1, 2, rsd(100000));

        Quote quote = calculator.calculate(
                PricingInput.intercity(BELGRADE, NOVI_SAD, cheapTariff, 94, STANDARD, CONFIG));

        assertThat(amountOf(quote, QuoteLineType.MINIMUM_ORDER)).isEqualTo(300000);
        assertThat(quote.total()).isEqualTo(rsd(400000));
    }

    @Test
    void theMinimumNeverFiresForTheShortestRealJob() {
        // 2 h × 2 000 = 4 000 = the floor exactly, so no top-up line
        assertThat(lineOf(hourly(2, STANDARD), QuoteLineType.MINIMUM_ORDER)).isEmpty();
    }

    @Test
    void breakdownAlwaysSumsToTheTotal() {
        for (Quote quote : new Quote[] {hourly(2, STANDARD), hourly(7, SAME_DAY),
                intercity(94, STANDARD), intercity(94, SAME_DAY)}) {
            long sum = quote.breakdown().stream().mapToLong(l -> l.amount().amountMinor()).sum();
            assertThat(sum).isEqualTo(quote.total().amountMinor());
        }
    }

    // --- currency mismatches ---

    @Test
    void rejectsAnHourlyRateInADifferentCurrencyThanTheConfig() {
        var eurRate = new HourlyRate(2, new Money(200000, "EUR"), 2);

        assertThatIllegalArgumentException().isThrownBy(() ->
                calculator.calculate(PricingInput.hourly(BELGRADE, eurRate, 2, STANDARD, CONFIG)));
    }

    @Test
    void rejectsATariffInADifferentCurrencyThanTheConfig() {
        var eurTariff = new RouteTariff(4, 1, 2, new Money(550000, "EUR"));

        assertThatIllegalArgumentException().isThrownBy(() ->
                calculator.calculate(PricingInput.intercity(BELGRADE, NOVI_SAD, eurTariff, 94, STANDARD, CONFIG)));
    }

    // --- helpers ---

    private Quote hourly(int hours, UrgencyOption urgency) {
        return calculator.calculate(PricingInput.hourly(BELGRADE, RATE, hours, urgency, CONFIG));
    }

    private Quote intercity(long distanceKm, UrgencyOption urgency) {
        return calculator.calculate(PricingInput.intercity(
                BELGRADE, NOVI_SAD, BELGRADE_TO_NOVI_SAD, distanceKm, urgency, CONFIG));
    }

    private static Money rsd(long amountMinor) {
        return new Money(amountMinor, "RSD");
    }

    private static Optional<Money> lineOf(Quote quote, QuoteLineType type) {
        return quote.breakdown().stream()
                .filter(l -> l.type() == type)
                .map(l -> l.amount())
                .findFirst();
    }

    private static long amountOf(Quote quote, QuoteLineType type) {
        return lineOf(quote, type).orElseThrow().amountMinor();
    }
}
