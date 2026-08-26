package com.dstack.deliverycalc.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import com.dstack.deliverycalc.application.port.in.CalculateQuoteCommand;
import com.dstack.deliverycalc.application.port.out.CityRepository;
import com.dstack.deliverycalc.application.port.out.TariffRepository;
import com.dstack.deliverycalc.domain.DistanceCalculator;
import com.dstack.deliverycalc.domain.PriceCalculator;
import com.dstack.deliverycalc.domain.model.City;
import com.dstack.deliverycalc.domain.model.LoadSizeOption;
import com.dstack.deliverycalc.domain.model.Money;
import com.dstack.deliverycalc.domain.model.PricingConfig;
import com.dstack.deliverycalc.domain.model.Quote;
import com.dstack.deliverycalc.domain.model.RouteTariff;
import com.dstack.deliverycalc.domain.model.UrgencyOption;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Wires QuoteService against in-memory ports — no Spring, no database. */
class QuoteServiceTest {

    private static final City BELGRADE = new City(1, "Белград", 44.7866, 20.4489, true);
    private static final City NOVI_SAD = new City(2, "Нови-Сад", 45.2671, 19.8335, true);
    private static final City NIS = new City(3, "Ниш", 43.3209, 21.8958, false);

    private static final RouteTariff BELGRADE_FLAT =
            new RouteTariff(1, 1, Optional.empty(), new Money(390000, "RSD"), Optional.empty());

    private TariffRepository tariffs = tariffRepository(List.of(BELGRADE_FLAT));

    @Test
    void computesIntercityQuoteWithTheGenericFormula() {
        Quote quote = service().calculate(command(1, 2, "LIGHT", "STANDARD"));

        long distanceKm = quote.distanceKm().orElseThrow();
        // Belgrade → Novi Sad: ~72 km straight line × 1.3 road factor
        assertThat(distanceKm).isBetween(90L, 98L);
        long expectedBase = 70000 + distanceKm * 2200;
        assertThat(quote.breakdown().getFirst().amount().amountMinor()).isEqualTo(expectedBase);
    }

    @Test
    void usesTheSameCityTariffWhenOriginEqualsDestination() {
        Quote quote = service().calculate(command(1, 1, "LIGHT", "STANDARD"));

        assertThat(quote.total()).isEqualTo(new Money(390000, "RSD"));
        assertThat(quote.distanceKm()).isEmpty();
    }

    @Test
    void prefersARouteSpecificTariffOverTheGenericFormula() {
        var override = new RouteTariff(2, 1, Optional.of(2L), new Money(500000, "RSD"), Optional.empty());
        tariffs = tariffRepository(List.of(BELGRADE_FLAT, override));

        Quote quote = service().calculate(command(1, 2, "LIGHT", "STANDARD"));

        assertThat(quote.total()).isEqualTo(new Money(500000, "RSD"));
    }

    @Test
    void rejectsAnUnknownOriginCity() {
        assertThatExceptionOfType(InvalidQuoteRequestException.class)
                .isThrownBy(() -> service().calculate(command(99, 2, "LIGHT", "STANDARD")))
                .satisfies(e -> assertThat(e.field()).isEqualTo("originCityId"));
    }

    @Test
    void rejectsAnInactiveDestinationCity() {
        assertThatExceptionOfType(InvalidQuoteRequestException.class)
                .isThrownBy(() -> service().calculate(command(1, 3, "LIGHT", "STANDARD")))
                .satisfies(e -> assertThat(e.field()).isEqualTo("destinationCityId"));
    }

    @Test
    void rejectsAnUnknownLoadSizeCode() {
        assertThatExceptionOfType(InvalidQuoteRequestException.class)
                .isThrownBy(() -> service().calculate(command(1, 2, "XL", "STANDARD")))
                .satisfies(e -> assertThat(e.field()).isEqualTo("loadSizeCode"));
    }

    @Test
    void rejectsAnUnknownUrgencyCode() {
        assertThatExceptionOfType(InvalidQuoteRequestException.class)
                .isThrownBy(() -> service().calculate(command(1, 2, "LIGHT", "NOW")))
                .satisfies(e -> assertThat(e.field()).isEqualTo("urgencyCode"));
    }

    private QuoteService service() {
        Map<String, LoadSizeOption> loadSizes = Map.of(
                "LIGHT", new LoadSizeOption(1, "LIGHT", "Мало вещей", new Money(0, "RSD")),
                "HEAVY", new LoadSizeOption(2, "HEAVY", "Много вещей", new Money(30000, "RSD")));
        Map<String, UrgencyOption> urgencies = Map.of(
                "STANDARD", new UrgencyOption(1, "STANDARD", "Обычная", Optional.empty(), Optional.empty()),
                "SAME_DAY", new UrgencyOption(2, "SAME_DAY", "Срочная",
                        Optional.of(new BigDecimal("1.5")), Optional.empty()));
        var config = new PricingConfig(new BigDecimal("1.3"),
                new Money(70000, "RSD"), new Money(2200, "RSD"),
                new Money(5000, "RSD"), new Money(390000, "RSD"));

        var cityRepository = new CityRepository() {
            @Override
            public Optional<City> findActiveById(long id) {
                return findAllActive().stream().filter(c -> c.id() == id).findFirst();
            }

            @Override
            public List<City> findAllActive() {
                return List.of(BELGRADE, NOVI_SAD, NIS).stream().filter(City::active).toList();
            }
        };
        return new QuoteService(
                cityRepository,
                tariffs,
                code -> Optional.ofNullable(loadSizes.get(code)),
                code -> Optional.ofNullable(urgencies.get(code)),
                () -> config,
                new DistanceCalculator(),
                new PriceCalculator());
    }

    private static TariffRepository tariffRepository(List<RouteTariff> rows) {
        return new TariffRepository() {
            @Override
            public Optional<RouteTariff> findSameCity(long cityId) {
                return rows.stream()
                        .filter(t -> t.isSameCity() && t.originCityId() == cityId)
                        .findFirst();
            }

            @Override
            public Optional<RouteTariff> findBetween(long originCityId, long destinationCityId) {
                return rows.stream()
                        .filter(t -> t.originCityId() == originCityId
                                && t.destinationCityId().equals(Optional.of(destinationCityId)))
                        .findFirst();
            }
        };
    }

    private static CalculateQuoteCommand command(long origin, long destination, String load, String urgency) {
        return new CalculateQuoteCommand(origin, destination, load, urgency);
    }
}
