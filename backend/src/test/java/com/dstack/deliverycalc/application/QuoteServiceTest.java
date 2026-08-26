package com.dstack.deliverycalc.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import com.dstack.deliverycalc.application.port.in.CalculateQuoteCommand;
import com.dstack.deliverycalc.application.port.out.CityRepository;
import com.dstack.deliverycalc.application.port.out.DistrictRepository;
import com.dstack.deliverycalc.application.port.out.TariffRepository;
import com.dstack.deliverycalc.domain.DistanceCalculator;
import com.dstack.deliverycalc.domain.PriceCalculator;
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
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Wires QuoteService against in-memory ports — no Spring, no database. */
class QuoteServiceTest {

    private static final City BELGRADE = new City(1, "Белград", 44.7866, 20.4489, true);
    private static final City NOVI_SAD = new City(2, "Нови-Сад", 45.2671, 19.8335, true);
    private static final City NIS = new City(3, "Ниш", 43.3209, 21.8958, false);

    private static final District VRACAR = new District(1, 1, "Врачар", new Money(0, "RSD"));
    private static final District GROCKA = new District(2, 1, "Гроцка", new Money(110000, "RSD"));
    private static final District NOVI_SAD_CENTRE = new District(3, 2, "Центр", new Money(0, "RSD"));

    private static final RouteTariff BELGRADE_FLAT =
            new RouteTariff(1, 1, Optional.empty(), new Money(390000, "RSD"), Optional.empty());

    private TariffRepository tariffs = tariffRepository(List.of(BELGRADE_FLAT));

    @Test
    void computesIntercityQuoteWithTheGenericFormula() {
        Quote quote = service().calculate(command(1, 2));

        long distanceKm = quote.distanceKm().orElseThrow();
        // Belgrade → Novi Sad: ~72 km straight line × 1.3 road factor
        assertThat(distanceKm).isBetween(90L, 98L);
        long expectedBase = 150000 + distanceKm * 3500;
        assertThat(quote.breakdown().getFirst().amount().amountMinor()).isEqualTo(expectedBase);
    }

    @Test
    void usesTheSameCityTariffWhenOriginEqualsDestination() {
        Quote quote = service().calculate(command(1, 1));

        assertThat(quote.total()).isEqualTo(new Money(390000, "RSD"));
        assertThat(quote.distanceKm()).isEmpty();
    }

    @Test
    void prefersARouteSpecificTariffOverTheGenericFormula() {
        var override = new RouteTariff(2, 1, Optional.of(2L), new Money(500000, "RSD"), Optional.empty());
        tariffs = tariffRepository(List.of(BELGRADE_FLAT, override));

        Quote quote = service().calculate(command(1, 2));

        assertThat(quote.total()).isEqualTo(new Money(500000, "RSD"));
    }

    @Test
    void appliesTheSelectedDistrictSurcharge() {
        Quote quote = service().calculate(new CalculateQuoteCommand(1, 1,
                Optional.of(VRACAR.id()), Optional.of(GROCKA.id()),
                "SMALL", "ONE", "ELEVATOR", "STANDARD"));

        assertThat(quote.destinationDistrict()).contains(GROCKA);
        assertThat(quote.breakdown()).anySatisfy(line -> {
            assertThat(line.type()).isEqualTo(QuoteLineType.DISTRICT);
            assertThat(line.amount().amountMinor()).isEqualTo(110000);
        });
    }

    @Test
    void rejectsADistrictThatBelongsToAnotherCity() {
        assertThatExceptionOfType(InvalidQuoteRequestException.class)
                .isThrownBy(() -> service().calculate(new CalculateQuoteCommand(1, 1,
                        Optional.of(NOVI_SAD_CENTRE.id()), Optional.empty(),
                        "SMALL", "ONE", "ELEVATOR", "STANDARD")))
                .satisfies(e -> assertThat(e.field()).isEqualTo("originDistrictId"));
    }

    @Test
    void rejectsAnUnknownDistrict() {
        assertThatExceptionOfType(InvalidQuoteRequestException.class)
                .isThrownBy(() -> service().calculate(new CalculateQuoteCommand(1, 1,
                        Optional.of(99L), Optional.empty(), "SMALL", "ONE", "ELEVATOR", "STANDARD")))
                .satisfies(e -> assertThat(e.field()).isEqualTo("originDistrictId"));
    }

    @Test
    void rejectsAnUnknownOriginCity() {
        assertThatExceptionOfType(InvalidQuoteRequestException.class)
                .isThrownBy(() -> service().calculate(command(99, 2)))
                .satisfies(e -> assertThat(e.field()).isEqualTo("originCityId"));
    }

    @Test
    void rejectsAnInactiveDestinationCity() {
        assertThatExceptionOfType(InvalidQuoteRequestException.class)
                .isThrownBy(() -> service().calculate(command(1, 3)))
                .satisfies(e -> assertThat(e.field()).isEqualTo("destinationCityId"));
    }

    @Test
    void rejectsUnknownOptionCodes() {
        assertThatExceptionOfType(InvalidQuoteRequestException.class)
                .isThrownBy(() -> service().calculate(new CalculateQuoteCommand(1, 2,
                        Optional.empty(), Optional.empty(), "XXL", "ONE", "ELEVATOR", "STANDARD")))
                .satisfies(e -> assertThat(e.field()).isEqualTo("loadSizeCode"));
        assertThatExceptionOfType(InvalidQuoteRequestException.class)
                .isThrownBy(() -> service().calculate(new CalculateQuoteCommand(1, 2,
                        Optional.empty(), Optional.empty(), "SMALL", "THREE", "ELEVATOR", "STANDARD")))
                .satisfies(e -> assertThat(e.field()).isEqualTo("crewCode"));
        assertThatExceptionOfType(InvalidQuoteRequestException.class)
                .isThrownBy(() -> service().calculate(new CalculateQuoteCommand(1, 2,
                        Optional.empty(), Optional.empty(), "SMALL", "ONE", "ROPE", "STANDARD")))
                .satisfies(e -> assertThat(e.field()).isEqualTo("accessCode"));
        assertThatExceptionOfType(InvalidQuoteRequestException.class)
                .isThrownBy(() -> service().calculate(new CalculateQuoteCommand(1, 2,
                        Optional.empty(), Optional.empty(), "SMALL", "ONE", "ELEVATOR", "NOW")))
                .satisfies(e -> assertThat(e.field()).isEqualTo("urgencyCode"));
    }

    private QuoteService service() {
        Map<String, LoadSizeOption> loadSizes = Map.of(
                "SMALL", new LoadSizeOption(1, "SMALL", "Небольшая посылка",
                        Optional.of("до 10 кг"), new Money(0, "RSD")),
                "MEDIUM", new LoadSizeOption(2, "MEDIUM", "Средний груз",
                        Optional.of("10–50 кг"), new Money(30000, "RSD")));
        Map<String, CrewOption> crews = Map.of(
                "ONE", new CrewOption(1, "ONE", "Водитель-грузчик", new Money(0, "RSD")),
                "TWO", new CrewOption(2, "TWO", "Водитель + грузчик", new Money(100000, "RSD")));
        Map<String, AccessOption> accesses = Map.of(
                "ELEVATOR", new AccessOption(1, "ELEVATOR", "Лифт есть", new Money(0, "RSD")),
                "STAIRS", new AccessOption(2, "STAIRS", "Без лифта", new Money(50000, "RSD")));
        Map<String, UrgencyOption> urgencies = Map.of(
                "STANDARD", new UrgencyOption(1, "STANDARD", "Обычная", Optional.empty(), Optional.empty()),
                "SAME_DAY", new UrgencyOption(2, "SAME_DAY", "Срочная",
                        Optional.of(new BigDecimal("1.5")), Optional.empty()));
        var config = new PricingConfig(new BigDecimal("1.3"),
                new Money(150000, "RSD"), new Money(3500, "RSD"),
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
        var districtRepository = new DistrictRepository() {
            private final List<District> rows = List.of(VRACAR, GROCKA, NOVI_SAD_CENTRE);

            @Override
            public Optional<District> findActiveById(long id) {
                return rows.stream().filter(d -> d.id() == id).findFirst();
            }

            @Override
            public List<District> findActiveByCityId(long cityId) {
                return rows.stream().filter(d -> d.cityId() == cityId).toList();
            }
        };

        return new QuoteService(
                cityRepository,
                districtRepository,
                tariffs,
                code -> Optional.ofNullable(loadSizes.get(code)),
                code -> Optional.ofNullable(crews.get(code)),
                code -> Optional.ofNullable(accesses.get(code)),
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

    private static CalculateQuoteCommand command(long origin, long destination) {
        return new CalculateQuoteCommand(origin, destination, Optional.empty(), Optional.empty(),
                "SMALL", "ONE", "ELEVATOR", "STANDARD");
    }
}
