package com.dstack.deliverycalc.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.dstack.deliverycalc.TestcontainersConfiguration;
import com.dstack.deliverycalc.adapter.persistence.JpaCityRepository;
import com.dstack.deliverycalc.adapter.persistence.JpaLoadSizeOptionRepository;
import com.dstack.deliverycalc.adapter.persistence.JpaPricingConfigRepository;
import com.dstack.deliverycalc.adapter.persistence.JpaRouteTariffRepository;
import com.dstack.deliverycalc.adapter.persistence.JpaUrgencyOptionRepository;
import com.dstack.deliverycalc.adapter.persistence.entity.CityEntity;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * Verifies that the Flyway migrations run clean against a fresh Postgres and
 * leave the expected seed data behind.
 */
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class MigrationsTest {

    @Autowired
    private JpaCityRepository cities;
    @Autowired
    private JpaRouteTariffRepository routeTariffs;
    @Autowired
    private JpaLoadSizeOptionRepository loadSizeOptions;
    @Autowired
    private JpaUrgencyOptionRepository urgencyOptions;
    @Autowired
    private JpaPricingConfigRepository pricingConfig;

    @Test
    void seedsEightCitiesWithOnlyBelgradeAndNoviSadActive() {
        assertThat(cities.count()).isEqualTo(8);
        assertThat(cities.findByActiveTrueOrderByName())
                .extracting(CityEntity::getName)
                .containsExactly("Белград", "Нови-Сад");
    }

    @Test
    void seedsBelgradeSameCityFlatTariff() {
        var belgrade = cities.findByActiveTrueOrderByName().getFirst();

        var tariff = routeTariffs.findByOriginCityIdAndDestinationCityIdIsNull(belgrade.getId()).orElseThrow();
        assertThat(tariff.getBaseFeeMinor()).isEqualTo(390000);
        assertThat(tariff.getPerKmRateMinor()).isNull();
        assertThat(tariff.getCurrency()).isEqualTo("RSD");
    }

    @Test
    void seedsLoadSizeOptions() {
        assertThat(loadSizeOptions.findByCode("LIGHT").orElseThrow().getSurchargeFeeMinor()).isZero();
        assertThat(loadSizeOptions.findByCode("HEAVY").orElseThrow().getSurchargeFeeMinor()).isEqualTo(30000);
    }

    @Test
    void seedsUrgencyOptions() {
        var standard = urgencyOptions.findByCode("STANDARD").orElseThrow();
        assertThat(standard.getMultiplier()).isNull();
        assertThat(standard.getFlatSurchargeMinor()).isNull();

        var sameDay = urgencyOptions.findByCode("SAME_DAY").orElseThrow();
        assertThat(sameDay.getMultiplier()).isEqualByComparingTo(new BigDecimal("1.5"));
    }

    @Test
    void seedsSingleRowPricingConfig() {
        var config = pricingConfig.findById(1L).orElseThrow();

        assertThat(config.getRoadDistanceFactor()).isEqualByComparingTo(new BigDecimal("1.3"));
        assertThat(config.getGenericBaseFeeMinor()).isEqualTo(70000);
        assertThat(config.getGenericPerKmRateMinor()).isEqualTo(2200);
        assertThat(config.getRoundingUnitMinor()).isEqualTo(5000);
        assertThat(config.getMinimumOrderMinor()).isEqualTo(390000);
        assertThat(config.getCurrency()).isEqualTo("RSD");
    }
}
