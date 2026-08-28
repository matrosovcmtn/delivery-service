package com.dstack.deliverycalc.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import com.dstack.deliverycalc.application.port.in.CalculateQuoteCommand;
import com.dstack.deliverycalc.application.port.out.CityRepository;
import com.dstack.deliverycalc.application.port.out.UrgencyOptionRepository;
import com.dstack.deliverycalc.domain.DistanceCalculator;
import com.dstack.deliverycalc.domain.PriceCalculator;
import com.dstack.deliverycalc.domain.model.City;
import com.dstack.deliverycalc.domain.model.HourlyRate;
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
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

/** Wires QuoteService against in-memory ports — no Spring, no database. */
class QuoteServiceTest {

    private static final City BELGRADE = new City(1, "Белград", 44.7866, 20.4489, true);
    private static final City NOVI_SAD = new City(2, "Нови-Сад", 45.2671, 19.8335, true);
    private static final City NIS = new City(3, "Ниш", 43.3209, 21.8958, false);

    private static final RouteTariff BELGRADE_TO_NOVI_SAD =
            new RouteTariff(1, 1, 2, new Money(550000, "RSD"));

    private List<RouteTariff> tariffs = List.of(BELGRADE_TO_NOVI_SAD);

    @Test
    void pricesAnInCityJobByTheHour() {
        Quote quote = service().calculate(sameCity(3));

        assertThat(quote.total()).isEqualTo(new Money(600000, "RSD"));
        assertThat(quote.estimatedHours()).hasValue(3);
        assertThat(quote.distanceKm()).isEmpty();
    }

    @Test
    void pricesAnIntercityJobByTheSeededTariff() {
        Quote quote = service().calculate(intercity());

        assertThat(quote.total()).isEqualTo(new Money(550000, "RSD"));
        assertThat(quote.breakdown()).extracting(l -> l.type()).containsExactly(QuoteLineType.ROUTE_FEE);
    }

    @Test
    void intercityQuoteStillReportsAnInformationalDistance() {
        // Belgrade → Novi Sad: ~72 km straight line × 1.3 road factor
        assertThat(service().calculate(intercity()).distanceKm()).hasValueSatisfying(km ->
                assertThat(km).isBetween(90L, 98L));
    }

    @Test
    void requiresHoursForAnInCityJob() {
        assertThatExceptionOfType(InvalidQuoteRequestException.class)
                .isThrownBy(() -> service().calculate(new CalculateQuoteCommand(
                        1, 1, OptionalInt.empty(), "STANDARD")))
                .satisfies(e -> assertThat(e.field()).isEqualTo("estimatedHours"))
                .withMessageContaining("required");
    }

    @Test
    void rejectsFewerHoursThanTheMinimum() {
        assertThatExceptionOfType(InvalidQuoteRequestException.class)
                .isThrownBy(() -> service().calculate(sameCity(1)))
                .satisfies(e -> assertThat(e.field()).isEqualTo("estimatedHours"))
                .withMessageContaining("at least 2");
    }

    @Test
    void ignoresHoursOnAnIntercityJob() {
        Quote quote = service().calculate(new CalculateQuoteCommand(1, 2, OptionalInt.of(9), "STANDARD"));

        assertThat(quote.total()).isEqualTo(new Money(550000, "RSD"));
        assertThat(quote.estimatedHours()).isEmpty();
    }

    @Test
    void rejectsAnIntercityRouteWithNoTariff() {
        tariffs = List.of();

        assertThatExceptionOfType(InvalidQuoteRequestException.class)
                .isThrownBy(() -> service().calculate(intercity()))
                .satisfies(e -> assertThat(e.field()).isEqualTo("destinationCityId"))
                .withMessageContaining("not served");
    }

    @Test
    void rejectsAnUnknownOriginCity() {
        assertThatExceptionOfType(InvalidQuoteRequestException.class)
                .isThrownBy(() -> service().calculate(new CalculateQuoteCommand(
                        99, 99, OptionalInt.of(2), "STANDARD")))
                .satisfies(e -> assertThat(e.field()).isEqualTo("originCityId"));
    }

    @Test
    void rejectsAnInactiveDestinationCity() {
        assertThatExceptionOfType(InvalidQuoteRequestException.class)
                .isThrownBy(() -> service().calculate(new CalculateQuoteCommand(
                        1, 3, OptionalInt.empty(), "STANDARD")))
                .satisfies(e -> assertThat(e.field()).isEqualTo("destinationCityId"));
    }

    @Test
    void rejectsAnUnknownUrgencyCode() {
        assertThatExceptionOfType(InvalidQuoteRequestException.class)
                .isThrownBy(() -> service().calculate(new CalculateQuoteCommand(
                        1, 1, OptionalInt.of(2), "NOW")))
                .satisfies(e -> assertThat(e.field()).isEqualTo("urgencyCode"));
    }

    private QuoteService service() {
        Map<String, UrgencyOption> urgencies = Map.of(
                "STANDARD", new UrgencyOption(1, "STANDARD", "Обычная", Optional.empty(), Optional.empty()),
                "SAME_DAY", new UrgencyOption(2, "SAME_DAY", "Срочная",
                        Optional.empty(), Optional.of(new Money(50000, "RSD"))));
        var config = new PricingConfig(new BigDecimal("1.3"),
                new Money(5000, "RSD"), new Money(400000, "RSD"));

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

        var urgencyRepository = new UrgencyOptionRepository() {
            @Override
            public Optional<UrgencyOption> findByCode(String code) {
                return Optional.ofNullable(urgencies.get(code));
            }

            @Override
            public List<UrgencyOption> findAllOrdered() {
                return List.copyOf(urgencies.values());
            }
        };

        return new QuoteService(
                cityRepository,
                () -> Optional.of(new HourlyRate(1, new Money(200000, "RSD"), 2)),
                (origin, destination) -> tariffs.stream()
                        .filter(t -> t.originCityId() == origin && t.destinationCityId() == destination)
                        .findFirst(),
                urgencyRepository,
                () -> config,
                new DistanceCalculator(),
                new PriceCalculator());
    }

    private static CalculateQuoteCommand sameCity(int hours) {
        return new CalculateQuoteCommand(1, 1, OptionalInt.of(hours), "STANDARD");
    }

    private static CalculateQuoteCommand intercity() {
        return new CalculateQuoteCommand(1, 2, OptionalInt.empty(), "STANDARD");
    }
}
