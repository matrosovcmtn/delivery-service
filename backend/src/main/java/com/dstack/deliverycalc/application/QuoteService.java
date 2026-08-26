package com.dstack.deliverycalc.application;

import com.dstack.deliverycalc.application.port.in.CalculateQuoteCommand;
import com.dstack.deliverycalc.application.port.in.CalculateQuoteUseCase;
import com.dstack.deliverycalc.application.port.out.CityRepository;
import com.dstack.deliverycalc.application.port.out.LoadSizeOptionRepository;
import com.dstack.deliverycalc.application.port.out.PricingConfigRepository;
import com.dstack.deliverycalc.application.port.out.TariffRepository;
import com.dstack.deliverycalc.application.port.out.UrgencyOptionRepository;
import com.dstack.deliverycalc.domain.DistanceCalculator;
import com.dstack.deliverycalc.domain.PriceCalculator;
import com.dstack.deliverycalc.domain.model.City;
import com.dstack.deliverycalc.domain.model.LoadSizeOption;
import com.dstack.deliverycalc.domain.model.PricingConfig;
import com.dstack.deliverycalc.domain.model.Quote;
import com.dstack.deliverycalc.domain.model.RouteTariff;
import com.dstack.deliverycalc.domain.model.UrgencyOption;
import java.util.Optional;

/** Orchestrates a quote calculation: resolves data via ports, delegates the math to the domain. */
public class QuoteService implements CalculateQuoteUseCase {

    private final CityRepository cities;
    private final TariffRepository tariffs;
    private final LoadSizeOptionRepository loadSizeOptions;
    private final UrgencyOptionRepository urgencyOptions;
    private final PricingConfigRepository pricingConfig;
    private final DistanceCalculator distanceCalculator;
    private final PriceCalculator priceCalculator;

    public QuoteService(CityRepository cities,
                        TariffRepository tariffs,
                        LoadSizeOptionRepository loadSizeOptions,
                        UrgencyOptionRepository urgencyOptions,
                        PricingConfigRepository pricingConfig,
                        DistanceCalculator distanceCalculator,
                        PriceCalculator priceCalculator) {
        this.cities = cities;
        this.tariffs = tariffs;
        this.loadSizeOptions = loadSizeOptions;
        this.urgencyOptions = urgencyOptions;
        this.pricingConfig = pricingConfig;
        this.distanceCalculator = distanceCalculator;
        this.priceCalculator = priceCalculator;
    }

    @Override
    public Quote calculate(CalculateQuoteCommand command) {
        City origin = activeCity(command.originCityId(), "originCityId");
        City destination = activeCity(command.destinationCityId(), "destinationCityId");
        LoadSizeOption loadSize = loadSizeOptions.findByCode(command.loadSizeCode())
                .orElseThrow(() -> new InvalidQuoteRequestException("loadSizeCode",
                        "unknown load size code: " + command.loadSizeCode()));
        UrgencyOption urgency = urgencyOptions.findByCode(command.urgencyCode())
                .orElseThrow(() -> new InvalidQuoteRequestException("urgencyCode",
                        "unknown urgency code: " + command.urgencyCode()));
        PricingConfig config = pricingConfig.get();

        Optional<RouteTariff> tariff = origin.id() == destination.id()
                ? tariffs.findSameCity(origin.id())
                : tariffs.findBetween(origin.id(), destination.id());
        long distanceKm = distanceCalculator.roadDistanceKm(origin, destination, config.roadDistanceFactor());

        return priceCalculator.calculate(origin, destination, tariff, distanceKm, loadSize, urgency, config);
    }

    private City activeCity(long id, String field) {
        return cities.findActiveById(id)
                .orElseThrow(() -> new InvalidQuoteRequestException(field, "must reference an active city"));
    }
}
