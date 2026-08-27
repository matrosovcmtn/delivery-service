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
    @Autowired
    private com.dstack.deliverycalc.adapter.persistence.JpaCityDistrictRepository cityDistricts;
    @Autowired
    private com.dstack.deliverycalc.adapter.persistence.JpaCrewOptionRepository crewOptions;
    @Autowired
    private com.dstack.deliverycalc.adapter.persistence.JpaAccessOptionRepository accessOptions;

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
    void seedsLoadSizeCategoriesWithRanges() {
        assertThat(loadSizeOptions.count()).isEqualTo(4);
        var small = loadSizeOptions.findByCode("SMALL").orElseThrow();
        assertThat(small.getSurchargeFeeMinor()).isZero();
        assertThat(small.getDescription()).contains("10 кг");
        assertThat(loadSizeOptions.findByCode("MEDIUM").orElseThrow().getSurchargeFeeMinor()).isEqualTo(30000);
        assertThat(loadSizeOptions.findByCode("LARGE").orElseThrow().getSurchargeFeeMinor()).isEqualTo(80000);
        assertThat(loadSizeOptions.findByCode("XLARGE").orElseThrow().getSurchargeFeeMinor()).isEqualTo(150000);
    }

    @Test
    void seedsBelgradeDistrictsWithRemotenessTiers() {
        var belgrade = cities.findByActiveTrueOrderByName().getFirst();
        var districts = cityDistricts.findByCityIdAndActiveTrueOrderBySurchargeFeeMinorAscNameAsc(
                belgrade.getId());

        assertThat(districts).hasSize(13);
        assertThat(districts.getFirst().getSurchargeFeeMinor()).isZero();
        assertThat(districts.getLast().getName()).isEqualTo("Гроцка");
        assertThat(districts.getLast().getSurchargeFeeMinor()).isEqualTo(110000);
        assertThat(districts).extracting(e -> e.getName()).contains("Врачар", "Нови-Београд", "Земун");
    }

    @Test
    void seedsCrewAndAccessOptions() {
        var oneLoader = crewOptions.findByCode("ONE").orElseThrow();
        assertThat(oneLoader.getSurchargeFeeMinor()).isZero();
        assertThat(oneLoader.getLabel()).isEqualTo("1 грузчик");
        assertThat(crewOptions.findByCode("TWO").orElseThrow().getSurchargeFeeMinor()).isEqualTo(100000);
        assertThat(accessOptions.findByCode("ELEVATOR").orElseThrow().getSurchargeFeeMinor()).isZero();
        assertThat(accessOptions.findByCode("STAIRS").orElseThrow().getSurchargeFeeMinor()).isEqualTo(50000);
    }

    @Test
    void seedsUrgencyOptions() {
        var standard = urgencyOptions.findByCode("STANDARD").orElseThrow();
        assertThat(standard.getMultiplier()).isNull();
        assertThat(standard.getFlatSurchargeMinor()).isNull();

        // V5 replaced the ×1.5 multiplier with a flat fee
        var sameDay = urgencyOptions.findByCode("SAME_DAY").orElseThrow();
        assertThat(sameDay.getMultiplier()).isNull();
        assertThat(sameDay.getFlatSurchargeMinor()).isEqualTo(50000);
    }

    @Test
    void seedsSingleRowPricingConfig() {
        var config = pricingConfig.findById(1L).orElseThrow();

        assertThat(config.getRoadDistanceFactor()).isEqualByComparingTo(new BigDecimal("1.3"));
        // Raised in V4 so the per-km component clears the minimum-order floor
        assertThat(config.getGenericBaseFeeMinor()).isEqualTo(150000);
        assertThat(config.getGenericPerKmRateMinor()).isEqualTo(3500);
        assertThat(config.getRoundingUnitMinor()).isEqualTo(5000);
        assertThat(config.getMinimumOrderMinor()).isEqualTo(390000);
        assertThat(config.getCurrency()).isEqualTo("RSD");
    }
}
