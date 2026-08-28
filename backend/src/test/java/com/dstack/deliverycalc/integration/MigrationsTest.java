package com.dstack.deliverycalc.integration;

import static org.assertj.core.api.Assertions.assertThat;

import com.dstack.deliverycalc.TestcontainersConfiguration;
import com.dstack.deliverycalc.adapter.persistence.JpaCityRepository;
import com.dstack.deliverycalc.adapter.persistence.JpaHourlyRateRepository;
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
    private JpaHourlyRateRepository hourlyRates;
    @Autowired
    private JpaRouteTariffRepository routeTariffs;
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
    void seedsTheHourlyRate() {
        var rate = hourlyRates.findFirstByActiveTrueOrderByIdAsc().orElseThrow();

        assertThat(rate.getRatePerHourMinor()).isEqualTo(200000);
        assertThat(rate.getMinimumHours()).isEqualTo(2);
        assertThat(rate.getCurrency()).isEqualTo("RSD");
    }

    @Test
    void seedsTheIntercityTariffInBothDirections() {
        var active = cities.findByActiveTrueOrderByName();
        long belgrade = active.get(0).getId();
        long noviSad = active.get(1).getId();

        assertThat(routeTariffs.count()).isEqualTo(2);
        assertThat(routeTariffs.findByOriginCityIdAndDestinationCityId(belgrade, noviSad).orElseThrow()
                .getFeeMinor()).isEqualTo(550000);
        assertThat(routeTariffs.findByOriginCityIdAndDestinationCityId(noviSad, belgrade).orElseThrow()
                .getFeeMinor()).isEqualTo(550000);
    }

    @Test
    void keepsNoSameCityTariffRows() {
        assertThat(routeTariffs.findAll())
                .allSatisfy(t -> assertThat(t.getOriginCityId()).isNotEqualTo(t.getDestinationCityId()));
    }

    @Test
    void seedsUrgencyOptions() {
        var standard = urgencyOptions.findByCode("STANDARD").orElseThrow();
        assertThat(standard.getMultiplier()).isNull();
        assertThat(standard.getFlatSurchargeMinor()).isNull();

        var sameDay = urgencyOptions.findByCode("SAME_DAY").orElseThrow();
        assertThat(sameDay.getMultiplier()).isNull();
        assertThat(sameDay.getFlatSurchargeMinor()).isEqualTo(50000);
    }

    @Test
    void seedsSingleRowPricingConfig() {
        var config = pricingConfig.findById(1L).orElseThrow();

        assertThat(config.getRoadDistanceFactor()).isEqualByComparingTo(new BigDecimal("1.3"));
        assertThat(config.getRoundingUnitMinor()).isEqualTo(5000);
        // 4 000 RSD = the 2 h minimum job (V6)
        assertThat(config.getMinimumOrderMinor()).isEqualTo(400000);
        assertThat(config.getCurrency()).isEqualTo("RSD");
    }
}
