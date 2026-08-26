package com.dstack.deliverycalc.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import com.dstack.deliverycalc.domain.model.City;
import com.dstack.deliverycalc.domain.model.LoadSizeOption;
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
 * The pricing rule matrix from SPEC §3. Amounts are minor units (para):
 * config under test = generic 700 RSD + 22 RSD/km, rounding to 50 RSD,
 * minimum order 3 900 RSD; Belgrade same-city flat 3 900 RSD.
 */
class PriceCalculatorTest {

    private static final City BELGRADE = new City(1, "Белград", 44.7866, 20.4489, true);
    private static final City NOVI_SAD = new City(2, "Нови-Сад", 45.2671, 19.8335, true);

    private static final PricingConfig CONFIG = new PricingConfig(new BigDecimal("1.3"),
            rsd(70000), rsd(2200), rsd(5000), rsd(390000));

    private static final RouteTariff BELGRADE_FLAT =
            new RouteTariff(1, 1, Optional.empty(), rsd(390000), Optional.empty());

    private static final LoadSizeOption LIGHT = new LoadSizeOption(1, "LIGHT", "Мало вещей", rsd(0));
    private static final LoadSizeOption HEAVY = new LoadSizeOption(2, "HEAVY", "Много вещей", rsd(30000));

    private static final UrgencyOption STANDARD =
            new UrgencyOption(1, "STANDARD", "Обычная", Optional.empty(), Optional.empty());
    private static final UrgencyOption SAME_DAY = new UrgencyOption(2, "SAME_DAY", "Срочная",
            Optional.of(new BigDecimal("1.5")), Optional.empty());

    private final PriceCalculator calculator = new PriceCalculator();

    @Test
    void sameCityFlatTariffChargesTheBaseFeeOnly() {
        Quote quote = calculator.calculate(BELGRADE, BELGRADE, Optional.of(BELGRADE_FLAT), 0,
                LIGHT, STANDARD, CONFIG);

        assertThat(quote.total()).isEqualTo(rsd(390000));
        assertThat(quote.breakdown()).extracting(l -> l.type())
                .containsExactly(QuoteLineType.ROUTE_BASE, QuoteLineType.LOAD_SIZE);
    }

    @Test
    void sameCityQuoteCarriesNoDistance() {
        Quote quote = calculator.calculate(BELGRADE, BELGRADE, Optional.of(BELGRADE_FLAT), 0,
                LIGHT, STANDARD, CONFIG);

        assertThat(quote.distanceKm()).isEmpty();
    }

    @Test
    void heavyLoadAddsItsSurcharge() {
        Quote quote = calculator.calculate(BELGRADE, BELGRADE, Optional.of(BELGRADE_FLAT), 0,
                HEAVY, STANDARD, CONFIG);

        assertThat(quote.total()).isEqualTo(rsd(420000));
        assertThat(amountOf(quote, QuoteLineType.LOAD_SIZE)).isEqualTo(30000);
    }

    @Test
    void lightLoadStillListsItsZeroSurchargeLine() {
        Quote quote = calculator.calculate(BELGRADE, BELGRADE, Optional.of(BELGRADE_FLAT), 0,
                LIGHT, STANDARD, CONFIG);

        assertThat(amountOf(quote, QuoteLineType.LOAD_SIZE)).isZero();
    }

    @Test
    void genericFormulaAppliesWhenRouteHasNoTariff() {
        // 700 + 150 km × 22 = 4 000 RSD — above the minimum, lands on the rounding unit
        Quote quote = calculator.calculate(BELGRADE, NOVI_SAD, Optional.empty(), 150,
                LIGHT, STANDARD, CONFIG);

        assertThat(quote.total()).isEqualTo(rsd(400000));
        assertThat(amountOf(quote, QuoteLineType.ROUTE_BASE)).isEqualTo(400000);
        assertThat(quote.distanceKm()).contains(150L);
    }

    @Test
    void routeTariffOverrideBeatsTheGenericFormula() {
        var override = new RouteTariff(2, 1, Optional.of(2L), rsd(100000), Optional.of(rsd(3000)));

        Quote quote = calculator.calculate(BELGRADE, NOVI_SAD, Optional.of(override), 100,
                LIGHT, STANDARD, CONFIG);

        assertThat(quote.total()).isEqualTo(rsd(400000));
    }

    @Test
    void flatIntercityTariffIgnoresDistance() {
        var flat = new RouteTariff(2, 1, Optional.of(2L), rsd(450000), Optional.empty());

        Quote quote = calculator.calculate(BELGRADE, NOVI_SAD, Optional.of(flat), 500,
                LIGHT, STANDARD, CONFIG);

        assertThat(quote.total()).isEqualTo(rsd(450000));
    }

    @Test
    void sameDayMultiplierAppliesToBasePlusLoadSurcharge() {
        // (3 900 + 300) × 1.5 = 6 300 RSD; the urgency line carries the delta
        Quote quote = calculator.calculate(BELGRADE, BELGRADE, Optional.of(BELGRADE_FLAT), 0,
                HEAVY, SAME_DAY, CONFIG);

        assertThat(quote.total()).isEqualTo(rsd(630000));
        assertThat(amountOf(quote, QuoteLineType.URGENCY)).isEqualTo(210000);
    }

    @Test
    void standardUrgencyAddsNoLine() {
        Quote quote = calculator.calculate(BELGRADE, BELGRADE, Optional.of(BELGRADE_FLAT), 0,
                LIGHT, STANDARD, CONFIG);

        assertThat(lineOf(quote, QuoteLineType.URGENCY)).isEmpty();
    }

    @Test
    void urgencyFlatSurchargeIsAddedAndListed() {
        var withFlat = new UrgencyOption(3, "SAME_DAY", "Срочная",
                Optional.empty(), Optional.of(rsd(50000)));

        Quote quote = calculator.calculate(BELGRADE, BELGRADE, Optional.of(BELGRADE_FLAT), 0,
                LIGHT, withFlat, CONFIG);

        assertThat(quote.total()).isEqualTo(rsd(440000));
        assertThat(amountOf(quote, QuoteLineType.URGENCY)).isEqualTo(50000);
    }

    @Test
    void urgencyMultiplierAndFlatSurchargeCombineInOneLine() {
        var both = new UrgencyOption(3, "SAME_DAY", "Срочная",
                Optional.of(new BigDecimal("1.5")), Optional.of(rsd(20000)));

        Quote quote = calculator.calculate(BELGRADE, BELGRADE, Optional.of(BELGRADE_FLAT), 0,
                LIGHT, both, CONFIG);

        // 3 900 × 1.5 + 200 = 6 050 RSD; urgency line = 1 950 + 200
        assertThat(quote.total()).isEqualTo(rsd(605000));
        assertThat(amountOf(quote, QuoteLineType.URGENCY)).isEqualTo(215000);
    }

    @Test
    void multiplierResultRoundsHalfUpToWholeMinorUnits() {
        var noRoundingNoMinimum = new PricingConfig(new BigDecimal("1.3"),
                rsd(70000), rsd(2200), rsd(1), rsd(0));
        var oddFlat = new RouteTariff(1, 1, Optional.empty(), rsd(33333), Optional.empty());

        Quote quote = calculator.calculate(BELGRADE, BELGRADE, Optional.of(oddFlat), 0,
                LIGHT, SAME_DAY, noRoundingNoMinimum);

        // 33 333 × 1.5 = 49 999.5 → 50 000
        assertThat(quote.total()).isEqualTo(rsd(50000));
    }

    @Test
    void totalRoundsDownToTheNearestUnitWithAnExplicitAdjustmentLine() {
        // 700 + 151 km × 22 = 4 022 RSD → 4 000 RSD, adjustment −22
        Quote quote = calculator.calculate(BELGRADE, NOVI_SAD, Optional.empty(), 151,
                LIGHT, STANDARD, CONFIG);

        assertThat(quote.total()).isEqualTo(rsd(400000));
        assertThat(amountOf(quote, QuoteLineType.ROUNDING)).isEqualTo(-2200);
    }

    @Test
    void totalRoundsUpToTheNearestUnitWithAnExplicitAdjustmentLine() {
        // 700 + 154 km × 22 = 4 088 RSD → 4 100 RSD, adjustment +12
        Quote quote = calculator.calculate(BELGRADE, NOVI_SAD, Optional.empty(), 154,
                LIGHT, STANDARD, CONFIG);

        assertThat(quote.total()).isEqualTo(rsd(410000));
        assertThat(amountOf(quote, QuoteLineType.ROUNDING)).isEqualTo(1200);
    }

    @Test
    void noRoundingLineWhenTotalAlreadyOnTheUnit() {
        Quote quote = calculator.calculate(BELGRADE, BELGRADE, Optional.of(BELGRADE_FLAT), 0,
                LIGHT, STANDARD, CONFIG);

        assertThat(lineOf(quote, QuoteLineType.ROUNDING)).isEmpty();
    }

    @Test
    void minimumOrderClampAddsAnExplicitTopUpLine() {
        // Novi Sad same-city has no tariff: generic base 700 RSD → clamped to 3 900
        Quote quote = calculator.calculate(NOVI_SAD, NOVI_SAD, Optional.empty(), 0,
                LIGHT, STANDARD, CONFIG);

        assertThat(quote.total()).isEqualTo(rsd(390000));
        assertThat(amountOf(quote, QuoteLineType.MINIMUM_ORDER)).isEqualTo(320000);
    }

    @Test
    void noClampLineWhenTotalMeetsTheMinimumExactly() {
        Quote quote = calculator.calculate(BELGRADE, BELGRADE, Optional.of(BELGRADE_FLAT), 0,
                LIGHT, STANDARD, CONFIG);

        assertThat(lineOf(quote, QuoteLineType.MINIMUM_ORDER)).isEmpty();
    }

    @Test
    void breakdownAlwaysSumsToTheTotal() {
        // rounding and clamp both fire: 700 + 17 km × 22 = 1 074 → 1 050 → 3 900
        Quote quote = calculator.calculate(BELGRADE, NOVI_SAD, Optional.empty(), 17,
                LIGHT, STANDARD, CONFIG);

        long sum = quote.breakdown().stream().mapToLong(l -> l.amount().amountMinor()).sum();
        assertThat(sum).isEqualTo(quote.total().amountMinor());
        assertThat(quote.total()).isEqualTo(rsd(390000));
    }

    @Test
    void rejectsTariffInADifferentCurrencyThanTheConfig() {
        var eurTariff = new RouteTariff(1, 1, Optional.empty(), new Money(390000, "EUR"), Optional.empty());

        assertThatIllegalArgumentException().isThrownBy(() ->
                calculator.calculate(BELGRADE, BELGRADE, Optional.of(eurTariff), 0, LIGHT, STANDARD, CONFIG));
    }

    @Test
    void rejectsNegativeDistance() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                calculator.calculate(BELGRADE, NOVI_SAD, Optional.empty(), -1, LIGHT, STANDARD, CONFIG));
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
