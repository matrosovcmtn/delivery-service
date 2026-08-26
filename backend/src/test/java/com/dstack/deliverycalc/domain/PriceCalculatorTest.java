package com.dstack.deliverycalc.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import com.dstack.deliverycalc.domain.model.AccessOption;
import com.dstack.deliverycalc.domain.model.City;
import com.dstack.deliverycalc.domain.model.CrewOption;
import com.dstack.deliverycalc.domain.model.District;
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
 * config under test = generic 1 500 RSD + 35 RSD/km, rounding to 50 RSD,
 * minimum order 3 900 RSD; Belgrade same-city flat 3 900 RSD; district
 * surcharges Врачар +0 / Звездара +200 / Гроцка +1 100.
 */
class PriceCalculatorTest {

    private static final City BELGRADE = new City(1, "Белград", 44.7866, 20.4489, true);
    private static final City NOVI_SAD = new City(2, "Нови-Сад", 45.2671, 19.8335, true);

    private static final PricingConfig CONFIG = new PricingConfig(new BigDecimal("1.3"),
            rsd(150000), rsd(3500), rsd(5000), rsd(390000));

    private static final RouteTariff BELGRADE_FLAT =
            new RouteTariff(1, 1, Optional.empty(), rsd(390000), Optional.empty());

    private static final District VRACAR = new District(1, 1, "Врачар", rsd(0));
    private static final District ZVEZDARA = new District(2, 1, "Звездара", rsd(20000));
    private static final District GROCKA = new District(3, 1, "Гроцка", rsd(110000));

    private static final LoadSizeOption SMALL =
            new LoadSizeOption(1, "SMALL", "Небольшая посылка", Optional.of("до 10 кг"), rsd(0));
    private static final LoadSizeOption MEDIUM =
            new LoadSizeOption(2, "MEDIUM", "Средний груз", Optional.of("10–50 кг"), rsd(30000));

    private static final CrewOption CREW_ONE = new CrewOption(1, "ONE", "Водитель-грузчик", rsd(0));
    private static final CrewOption CREW_TWO = new CrewOption(2, "TWO", "Водитель + грузчик", rsd(100000));

    private static final AccessOption ELEVATOR = new AccessOption(1, "ELEVATOR", "Лифт есть", rsd(0));
    private static final AccessOption STAIRS = new AccessOption(2, "STAIRS", "Без лифта", rsd(50000));

    private static final UrgencyOption STANDARD =
            new UrgencyOption(1, "STANDARD", "Обычная", Optional.empty(), Optional.empty());
    private static final UrgencyOption SAME_DAY = new UrgencyOption(2, "SAME_DAY", "Срочная",
            Optional.of(new BigDecimal("1.5")), Optional.empty());

    private final PriceCalculator calculator = new PriceCalculator();

    // --- route resolution ---

    @Test
    void sameCityFlatTariffChargesTheBaseFeeOnly() {
        Quote quote = belgradeFlat(SMALL, CREW_ONE, ELEVATOR, STANDARD);

        assertThat(quote.total()).isEqualTo(rsd(390000));
        assertThat(quote.breakdown()).extracting(l -> l.type())
                .containsExactly(QuoteLineType.ROUTE_BASE, QuoteLineType.LOAD_SIZE);
    }

    @Test
    void sameCityQuoteCarriesNoDistance() {
        assertThat(belgradeFlat(SMALL, CREW_ONE, ELEVATOR, STANDARD).distanceKm()).isEmpty();
    }

    @Test
    void genericFormulaAppliesWhenRouteHasNoTariff() {
        // 1 500 + 100 km × 35 = 5 000 RSD
        Quote quote = calculate(BELGRADE, NOVI_SAD, Optional.empty(), 100,
                Optional.empty(), Optional.empty(), SMALL, CREW_ONE, ELEVATOR, STANDARD);

        assertThat(quote.total()).isEqualTo(rsd(500000));
        assertThat(amountOf(quote, QuoteLineType.ROUTE_BASE)).isEqualTo(500000);
        assertThat(quote.distanceKm()).contains(100L);
    }

    @Test
    void routeTariffOverrideBeatsTheGenericFormula() {
        var override = new RouteTariff(2, 1, Optional.of(2L), rsd(100000), Optional.of(rsd(3000)));

        Quote quote = calculate(BELGRADE, NOVI_SAD, Optional.of(override), 100,
                Optional.empty(), Optional.empty(), SMALL, CREW_ONE, ELEVATOR, STANDARD);

        assertThat(quote.total()).isEqualTo(rsd(400000));
    }

    @Test
    void flatIntercityTariffIgnoresDistance() {
        var flat = new RouteTariff(2, 1, Optional.of(2L), rsd(450000), Optional.empty());

        Quote quote = calculate(BELGRADE, NOVI_SAD, Optional.of(flat), 500,
                Optional.empty(), Optional.empty(), SMALL, CREW_ONE, ELEVATOR, STANDARD);

        assertThat(quote.total()).isEqualTo(rsd(450000));
    }

    // --- districts ---

    @Test
    void districtSurchargeUsesTheFartherEndpoint() {
        Quote quote = calculate(BELGRADE, BELGRADE, Optional.of(BELGRADE_FLAT), 0,
                Optional.of(VRACAR), Optional.of(GROCKA), SMALL, CREW_ONE, ELEVATOR, STANDARD);

        assertThat(amountOf(quote, QuoteLineType.DISTRICT)).isEqualTo(110000);
        assertThat(quote.total()).isEqualTo(rsd(500000));
    }

    @Test
    void singleSelectedDistrictSurchargeApplies() {
        Quote quote = calculate(BELGRADE, BELGRADE, Optional.of(BELGRADE_FLAT), 0,
                Optional.of(ZVEZDARA), Optional.empty(), SMALL, CREW_ONE, ELEVATOR, STANDARD);

        assertThat(amountOf(quote, QuoteLineType.DISTRICT)).isEqualTo(20000);
        assertThat(quote.total()).isEqualTo(rsd(410000));
    }

    @Test
    void zeroDistrictSurchargeAddsNoLine() {
        Quote quote = calculate(BELGRADE, BELGRADE, Optional.of(BELGRADE_FLAT), 0,
                Optional.of(VRACAR), Optional.of(VRACAR), SMALL, CREW_ONE, ELEVATOR, STANDARD);

        assertThat(lineOf(quote, QuoteLineType.DISTRICT)).isEmpty();
        assertThat(quote.total()).isEqualTo(rsd(390000));
    }

    // --- load size, crew, access ---

    @Test
    void mediumLoadAddsItsSurcharge() {
        Quote quote = belgradeFlat(MEDIUM, CREW_ONE, ELEVATOR, STANDARD);

        assertThat(quote.total()).isEqualTo(rsd(420000));
        assertThat(amountOf(quote, QuoteLineType.LOAD_SIZE)).isEqualTo(30000);
    }

    @Test
    void smallestLoadStillListsItsZeroSurchargeLine() {
        assertThat(amountOf(belgradeFlat(SMALL, CREW_ONE, ELEVATOR, STANDARD), QuoteLineType.LOAD_SIZE))
                .isZero();
    }

    @Test
    void extraLoaderAddsTheCrewSurcharge() {
        Quote quote = belgradeFlat(SMALL, CREW_TWO, ELEVATOR, STANDARD);

        assertThat(amountOf(quote, QuoteLineType.CREW)).isEqualTo(100000);
        assertThat(quote.total()).isEqualTo(rsd(490000));
    }

    @Test
    void driverOnlyCrewAddsNoLine() {
        assertThat(lineOf(belgradeFlat(SMALL, CREW_ONE, ELEVATOR, STANDARD), QuoteLineType.CREW)).isEmpty();
    }

    @Test
    void stairsAboveFirstFloorAddTheAccessSurcharge() {
        Quote quote = belgradeFlat(SMALL, CREW_ONE, STAIRS, STANDARD);

        assertThat(amountOf(quote, QuoteLineType.ACCESS)).isEqualTo(50000);
        assertThat(quote.total()).isEqualTo(rsd(440000));
    }

    @Test
    void elevatorAccessAddsNoLine() {
        assertThat(lineOf(belgradeFlat(SMALL, CREW_ONE, ELEVATOR, STANDARD), QuoteLineType.ACCESS)).isEmpty();
    }

    // --- urgency ---

    @Test
    void sameDayMultiplierAppliesToBasePlusLoadSurcharge() {
        // (3 900 + 300) × 1.5 = 6 300 RSD; the urgency line carries the delta
        Quote quote = belgradeFlat(MEDIUM, CREW_ONE, ELEVATOR, SAME_DAY);

        assertThat(quote.total()).isEqualTo(rsd(630000));
        assertThat(amountOf(quote, QuoteLineType.URGENCY)).isEqualTo(210000);
    }

    @Test
    void urgencyMultiplierAppliesAfterAllSurcharges() {
        // (3 900 + 1 100 + 300 + 1 000 + 500) × 1.5 = 10 200 RSD
        Quote quote = calculate(BELGRADE, BELGRADE, Optional.of(BELGRADE_FLAT), 0,
                Optional.of(VRACAR), Optional.of(GROCKA), MEDIUM, CREW_TWO, STAIRS, SAME_DAY);

        assertThat(amountOf(quote, QuoteLineType.URGENCY)).isEqualTo(340000);
        assertThat(quote.total()).isEqualTo(rsd(1020000));
    }

    @Test
    void standardUrgencyAddsNoLine() {
        assertThat(lineOf(belgradeFlat(SMALL, CREW_ONE, ELEVATOR, STANDARD), QuoteLineType.URGENCY)).isEmpty();
    }

    @Test
    void urgencyFlatSurchargeIsAddedAndListed() {
        var withFlat = new UrgencyOption(3, "SAME_DAY", "Срочная",
                Optional.empty(), Optional.of(rsd(50000)));

        Quote quote = belgradeFlat(SMALL, CREW_ONE, ELEVATOR, withFlat);

        assertThat(quote.total()).isEqualTo(rsd(440000));
        assertThat(amountOf(quote, QuoteLineType.URGENCY)).isEqualTo(50000);
    }

    @Test
    void urgencyMultiplierAndFlatSurchargeCombineInOneLine() {
        var both = new UrgencyOption(3, "SAME_DAY", "Срочная",
                Optional.of(new BigDecimal("1.5")), Optional.of(rsd(20000)));

        // 3 900 × 1.5 + 200 = 6 050 RSD; urgency line = 1 950 + 200
        Quote quote = belgradeFlat(SMALL, CREW_ONE, ELEVATOR, both);

        assertThat(quote.total()).isEqualTo(rsd(605000));
        assertThat(amountOf(quote, QuoteLineType.URGENCY)).isEqualTo(215000);
    }

    @Test
    void multiplierResultRoundsHalfUpToWholeMinorUnits() {
        var noRoundingNoMinimum = new PricingConfig(new BigDecimal("1.3"),
                rsd(150000), rsd(3500), rsd(1), rsd(0));
        var oddFlat = new RouteTariff(1, 1, Optional.empty(), rsd(33333), Optional.empty());

        // 33 333 × 1.5 = 49 999.5 → 50 000
        Quote quote = calculator.calculate(new PricingInput(BELGRADE, BELGRADE, Optional.of(oddFlat), 0,
                Optional.empty(), Optional.empty(), SMALL, CREW_ONE, ELEVATOR, SAME_DAY, noRoundingNoMinimum));

        assertThat(quote.total()).isEqualTo(rsd(50000));
    }

    // --- rounding and minimum ---

    @Test
    void totalRoundsDownToTheNearestUnitWithAnExplicitAdjustmentLine() {
        // 1 500 + 93 km × 35 = 4 755 RSD → 4 750, adjustment −5
        Quote quote = calculate(BELGRADE, NOVI_SAD, Optional.empty(), 93,
                Optional.empty(), Optional.empty(), SMALL, CREW_ONE, ELEVATOR, STANDARD);

        assertThat(quote.total()).isEqualTo(rsd(475000));
        assertThat(amountOf(quote, QuoteLineType.ROUNDING)).isEqualTo(-500);
    }

    @Test
    void totalRoundsUpToTheNearestUnitWithAnExplicitAdjustmentLine() {
        // 1 500 + 94 km × 35 = 4 790 RSD → 4 800, adjustment +10
        Quote quote = calculate(BELGRADE, NOVI_SAD, Optional.empty(), 94,
                Optional.empty(), Optional.empty(), SMALL, CREW_ONE, ELEVATOR, STANDARD);

        assertThat(quote.total()).isEqualTo(rsd(480000));
        assertThat(amountOf(quote, QuoteLineType.ROUNDING)).isEqualTo(1000);
    }

    @Test
    void noRoundingLineWhenTotalAlreadyOnTheUnit() {
        assertThat(lineOf(belgradeFlat(SMALL, CREW_ONE, ELEVATOR, STANDARD), QuoteLineType.ROUNDING))
                .isEmpty();
    }

    @Test
    void minimumOrderClampAddsAnExplicitTopUpLine() {
        // Novi Sad same-city has no tariff: generic base 1 500 RSD → clamped to 3 900
        Quote quote = calculate(NOVI_SAD, NOVI_SAD, Optional.empty(), 0,
                Optional.empty(), Optional.empty(), SMALL, CREW_ONE, ELEVATOR, STANDARD);

        assertThat(quote.total()).isEqualTo(rsd(390000));
        assertThat(amountOf(quote, QuoteLineType.MINIMUM_ORDER)).isEqualTo(240000);
    }

    @Test
    void noClampLineWhenTotalMeetsTheMinimumExactly() {
        assertThat(lineOf(belgradeFlat(SMALL, CREW_ONE, ELEVATOR, STANDARD), QuoteLineType.MINIMUM_ORDER))
                .isEmpty();
    }

    @Test
    void breakdownAlwaysSumsToTheTotal() {
        // rounding and clamp both fire: 1 500 + 17 km × 35 = 2 095 → 2 100 → 3 900
        Quote quote = calculate(BELGRADE, NOVI_SAD, Optional.empty(), 17,
                Optional.empty(), Optional.empty(), SMALL, CREW_ONE, ELEVATOR, STANDARD);

        long sum = quote.breakdown().stream().mapToLong(l -> l.amount().amountMinor()).sum();
        assertThat(sum).isEqualTo(quote.total().amountMinor());
        assertThat(quote.total()).isEqualTo(rsd(390000));
    }

    // --- invalid input ---

    @Test
    void rejectsTariffInADifferentCurrencyThanTheConfig() {
        var eurTariff = new RouteTariff(1, 1, Optional.empty(), new Money(390000, "EUR"), Optional.empty());

        assertThatIllegalArgumentException().isThrownBy(() ->
                calculate(BELGRADE, BELGRADE, Optional.of(eurTariff), 0,
                        Optional.empty(), Optional.empty(), SMALL, CREW_ONE, ELEVATOR, STANDARD));
    }

    @Test
    void rejectsNegativeDistance() {
        assertThatIllegalArgumentException().isThrownBy(() ->
                new PricingInput(BELGRADE, NOVI_SAD, Optional.empty(), -1,
                        Optional.empty(), Optional.empty(), SMALL, CREW_ONE, ELEVATOR, STANDARD, CONFIG));
    }

    // --- helpers ---

    private Quote belgradeFlat(LoadSizeOption loadSize, CrewOption crew, AccessOption access,
                               UrgencyOption urgency) {
        return calculate(BELGRADE, BELGRADE, Optional.of(BELGRADE_FLAT), 0,
                Optional.empty(), Optional.empty(), loadSize, crew, access, urgency);
    }

    private Quote calculate(City origin, City destination, Optional<RouteTariff> tariff, long distanceKm,
                            Optional<District> originDistrict, Optional<District> destinationDistrict,
                            LoadSizeOption loadSize, CrewOption crew, AccessOption access,
                            UrgencyOption urgency) {
        return calculator.calculate(new PricingInput(origin, destination, tariff, distanceKm,
                originDistrict, destinationDistrict, loadSize, crew, access, urgency, CONFIG));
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
