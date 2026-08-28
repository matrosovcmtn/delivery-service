package com.dstack.deliverycalc.config;

import com.dstack.deliverycalc.application.CityService;
import com.dstack.deliverycalc.application.PricingOptionsService;
import com.dstack.deliverycalc.application.QuoteService;
import com.dstack.deliverycalc.application.port.out.CityRepository;
import com.dstack.deliverycalc.application.port.out.HourlyRateRepository;
import com.dstack.deliverycalc.application.port.out.PricingConfigRepository;
import com.dstack.deliverycalc.application.port.out.TariffRepository;
import com.dstack.deliverycalc.application.port.out.UrgencyOptionRepository;
import com.dstack.deliverycalc.domain.DistanceCalculator;
import com.dstack.deliverycalc.domain.PriceCalculator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Wires the framework-free application and domain classes as beans. Domain
 * and application code carries no Spring annotations — this is the only
 * place that knows both worlds.
 */
@Configuration
class ApplicationConfig {

    @Bean
    DistanceCalculator distanceCalculator() {
        return new DistanceCalculator();
    }

    @Bean
    PriceCalculator priceCalculator() {
        return new PriceCalculator();
    }

    @Bean
    QuoteService quoteService(CityRepository cities,
                              HourlyRateRepository hourlyRates,
                              TariffRepository tariffs,
                              UrgencyOptionRepository urgencyOptions,
                              PricingConfigRepository pricingConfig,
                              DistanceCalculator distanceCalculator,
                              PriceCalculator priceCalculator) {
        return new QuoteService(cities, hourlyRates, tariffs, urgencyOptions, pricingConfig,
                distanceCalculator, priceCalculator);
    }

    @Bean
    CityService cityService(CityRepository cities) {
        return new CityService(cities);
    }

    @Bean
    PricingOptionsService pricingOptionsService(HourlyRateRepository hourlyRates,
                                                UrgencyOptionRepository urgencyOptions) {
        return new PricingOptionsService(hourlyRates, urgencyOptions);
    }
}
