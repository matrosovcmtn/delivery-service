package com.dstack.deliverycalc.application;

import com.dstack.deliverycalc.application.port.in.CalculateQuoteCommand;
import com.dstack.deliverycalc.application.port.in.CalculateQuoteUseCase;
import com.dstack.deliverycalc.application.port.out.CityRepository;
import com.dstack.deliverycalc.application.port.out.HourlyRateRepository;
import com.dstack.deliverycalc.application.port.out.PricingConfigRepository;
import com.dstack.deliverycalc.application.port.out.TariffRepository;
import com.dstack.deliverycalc.application.port.out.UrgencyOptionRepository;
import com.dstack.deliverycalc.domain.DistanceCalculator;
import com.dstack.deliverycalc.domain.PriceCalculator;
import com.dstack.deliverycalc.domain.PricingInput;
import com.dstack.deliverycalc.domain.model.City;
import com.dstack.deliverycalc.domain.model.HourlyRate;
import com.dstack.deliverycalc.domain.model.PricingConfig;
import com.dstack.deliverycalc.domain.model.Quote;
import com.dstack.deliverycalc.domain.model.RouteTariff;
import com.dstack.deliverycalc.domain.model.UrgencyOption;

/** Orchestrates a quote calculation: resolves data via ports, delegates the math to the domain. */
public class QuoteService implements CalculateQuoteUseCase {

    private final CityRepository cities;
    private final HourlyRateRepository hourlyRates;
    private final TariffRepository tariffs;
    private final UrgencyOptionRepository urgencyOptions;
    private final PricingConfigRepository pricingConfig;
    private final DistanceCalculator distanceCalculator;
    private final PriceCalculator priceCalculator;

    public QuoteService(CityRepository cities,
                        HourlyRateRepository hourlyRates,
                        TariffRepository tariffs,
                        UrgencyOptionRepository urgencyOptions,
                        PricingConfigRepository pricingConfig,
                        DistanceCalculator distanceCalculator,
                        PriceCalculator priceCalculator) {
        this.cities = cities;
        this.hourlyRates = hourlyRates;
        this.tariffs = tariffs;
        this.urgencyOptions = urgencyOptions;
        this.pricingConfig = pricingConfig;
        this.distanceCalculator = distanceCalculator;
        this.priceCalculator = priceCalculator;
    }

    @Override
    public Quote calculate(CalculateQuoteCommand command) {
        City origin = activeCity(command.originCityId(), "originCityId");
        City destination = activeCity(command.destinationCityId(), "destinationCityId");
        UrgencyOption urgency = urgencyOptions.findByCode(command.urgencyCode())
                .orElseThrow(() -> new InvalidQuoteRequestException("urgencyCode",
                        "unknown urgency code: " + command.urgencyCode()));
        PricingConfig config = pricingConfig.get();

        PricingInput input = origin.id() == destination.id()
                ? hourlyInput(origin, command, urgency, config)
                : intercityInput(origin, destination, urgency, config);
        return priceCalculator.calculate(input);
    }

    private PricingInput hourlyInput(City city, CalculateQuoteCommand command,
                                     UrgencyOption urgency, PricingConfig config) {
        HourlyRate rate = hourlyRates.findActive()
                .orElseThrow(() -> new IllegalStateException(
                        "no active hourly rate — the database was not seeded"));
        int hours = command.estimatedHours().orElseThrow(() -> new InvalidQuoteRequestException(
                "estimatedHours", "is required for delivery within one city"));
        if (hours < rate.minimumHours()) {
            throw new InvalidQuoteRequestException("estimatedHours",
                    "must be at least " + rate.minimumHours());
        }
        return PricingInput.hourly(city, rate, hours, urgency, config);
    }

    private PricingInput intercityInput(City origin, City destination,
                                        UrgencyOption urgency, PricingConfig config) {
        RouteTariff tariff = tariffs.findBetween(origin.id(), destination.id())
                .orElseThrow(() -> new InvalidQuoteRequestException("destinationCityId",
                        "route %s → %s is not served".formatted(origin.name(), destination.name())));
        long distanceKm = distanceCalculator.roadDistanceKm(origin, destination, config.roadDistanceFactor());
        return PricingInput.intercity(origin, destination, tariff, distanceKm, urgency, config);
    }

    private City activeCity(long id, String field) {
        return cities.findActiveById(id)
                .orElseThrow(() -> new InvalidQuoteRequestException(field, "must reference an active city"));
    }
}
