package com.dstack.deliverycalc.application;

import com.dstack.deliverycalc.application.port.in.CalculateQuoteCommand;
import com.dstack.deliverycalc.application.port.in.CalculateQuoteUseCase;
import com.dstack.deliverycalc.application.port.out.AccessOptionRepository;
import com.dstack.deliverycalc.application.port.out.CityRepository;
import com.dstack.deliverycalc.application.port.out.CrewOptionRepository;
import com.dstack.deliverycalc.application.port.out.DistrictRepository;
import com.dstack.deliverycalc.application.port.out.LoadSizeOptionRepository;
import com.dstack.deliverycalc.application.port.out.PricingConfigRepository;
import com.dstack.deliverycalc.application.port.out.TariffRepository;
import com.dstack.deliverycalc.application.port.out.UrgencyOptionRepository;
import com.dstack.deliverycalc.domain.DistanceCalculator;
import com.dstack.deliverycalc.domain.PriceCalculator;
import com.dstack.deliverycalc.domain.PricingInput;
import com.dstack.deliverycalc.domain.model.AccessOption;
import com.dstack.deliverycalc.domain.model.City;
import com.dstack.deliverycalc.domain.model.CrewOption;
import com.dstack.deliverycalc.domain.model.District;
import com.dstack.deliverycalc.domain.model.LoadSizeOption;
import com.dstack.deliverycalc.domain.model.PricingConfig;
import com.dstack.deliverycalc.domain.model.Quote;
import com.dstack.deliverycalc.domain.model.RouteTariff;
import com.dstack.deliverycalc.domain.model.UrgencyOption;
import java.util.Optional;

/** Orchestrates a quote calculation: resolves data via ports, delegates the math to the domain. */
public class QuoteService implements CalculateQuoteUseCase {

    private final CityRepository cities;
    private final DistrictRepository districts;
    private final TariffRepository tariffs;
    private final LoadSizeOptionRepository loadSizeOptions;
    private final CrewOptionRepository crewOptions;
    private final AccessOptionRepository accessOptions;
    private final UrgencyOptionRepository urgencyOptions;
    private final PricingConfigRepository pricingConfig;
    private final DistanceCalculator distanceCalculator;
    private final PriceCalculator priceCalculator;

    public QuoteService(CityRepository cities,
                        DistrictRepository districts,
                        TariffRepository tariffs,
                        LoadSizeOptionRepository loadSizeOptions,
                        CrewOptionRepository crewOptions,
                        AccessOptionRepository accessOptions,
                        UrgencyOptionRepository urgencyOptions,
                        PricingConfigRepository pricingConfig,
                        DistanceCalculator distanceCalculator,
                        PriceCalculator priceCalculator) {
        this.cities = cities;
        this.districts = districts;
        this.tariffs = tariffs;
        this.loadSizeOptions = loadSizeOptions;
        this.crewOptions = crewOptions;
        this.accessOptions = accessOptions;
        this.urgencyOptions = urgencyOptions;
        this.pricingConfig = pricingConfig;
        this.distanceCalculator = distanceCalculator;
        this.priceCalculator = priceCalculator;
    }

    @Override
    public Quote calculate(CalculateQuoteCommand command) {
        City origin = activeCity(command.originCityId(), "originCityId");
        City destination = activeCity(command.destinationCityId(), "destinationCityId");
        Optional<District> originDistrict =
                district(command.originDistrictId(), origin, "originDistrictId");
        Optional<District> destinationDistrict =
                district(command.destinationDistrictId(), destination, "destinationDistrictId");
        LoadSizeOption loadSize = loadSizeOptions.findByCode(command.loadSizeCode())
                .orElseThrow(() -> new InvalidQuoteRequestException("loadSizeCode",
                        "unknown load size code: " + command.loadSizeCode()));
        CrewOption crew = crewOptions.findByCode(command.crewCode())
                .orElseThrow(() -> new InvalidQuoteRequestException("crewCode",
                        "unknown crew code: " + command.crewCode()));
        AccessOption access = accessOptions.findByCode(command.accessCode())
                .orElseThrow(() -> new InvalidQuoteRequestException("accessCode",
                        "unknown access code: " + command.accessCode()));
        UrgencyOption urgency = urgencyOptions.findByCode(command.urgencyCode())
                .orElseThrow(() -> new InvalidQuoteRequestException("urgencyCode",
                        "unknown urgency code: " + command.urgencyCode()));
        PricingConfig config = pricingConfig.get();

        Optional<RouteTariff> tariff = origin.id() == destination.id()
                ? tariffs.findSameCity(origin.id())
                : tariffs.findBetween(origin.id(), destination.id());
        long distanceKm = distanceCalculator.roadDistanceKm(origin, destination, config.roadDistanceFactor());

        return priceCalculator.calculate(new PricingInput(origin, destination, tariff, distanceKm,
                originDistrict, destinationDistrict, loadSize, crew, access, urgency, config));
    }

    private City activeCity(long id, String field) {
        return cities.findActiveById(id)
                .orElseThrow(() -> new InvalidQuoteRequestException(field, "must reference an active city"));
    }

    private Optional<District> district(Optional<Long> districtId, City city, String field) {
        return districtId.map(id -> {
            District district = districts.findActiveById(id)
                    .orElseThrow(() -> new InvalidQuoteRequestException(field,
                            "must reference an active district"));
            if (district.cityId() != city.id()) {
                throw new InvalidQuoteRequestException(field,
                        "district %s does not belong to city %s".formatted(district.name(), city.name()));
            }
            return district;
        });
    }
}
