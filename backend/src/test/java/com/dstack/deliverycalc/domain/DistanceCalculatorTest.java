package com.dstack.deliverycalc.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import com.dstack.deliverycalc.domain.model.City;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class DistanceCalculatorTest {

    private static final City BELGRADE = new City(1, "Белград", 44.7866, 20.4489, true);
    private static final City NOVI_SAD = new City(2, "Нови-Сад", 45.2671, 19.8335, true);

    private final DistanceCalculator calculator = new DistanceCalculator();

    @Test
    void sameCityHasZeroDistance() {
        assertThat(calculator.roadDistanceKm(BELGRADE, BELGRADE, new BigDecimal("1.3"))).isZero();
    }

    @Test
    void haversineMatchesOneDegreeOfLongitudeAtTheEquator() {
        var a = new City(10, "A", 0, 0, true);
        var b = new City(11, "B", 0, 1, true);

        assertThat(calculator.haversineKm(a, b)).isCloseTo(111.19, within(0.1));
    }

    @Test
    void belgradeToNoviSadStraightLineIsAbout72Km() {
        assertThat(calculator.haversineKm(BELGRADE, NOVI_SAD)).isCloseTo(72.1, within(2.0));
    }

    @Test
    void roadDistanceAppliesFactorAndRoundsToWholeKm() {
        var a = new City(10, "A", 0, 0, true);
        var b = new City(11, "B", 0, 1, true);

        // 111.1949 km × 2.0 = 222.39 → 222
        assertThat(calculator.roadDistanceKm(a, b, new BigDecimal("2.0"))).isEqualTo(222);
    }
}
