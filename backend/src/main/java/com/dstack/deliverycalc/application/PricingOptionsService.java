package com.dstack.deliverycalc.application;

import com.dstack.deliverycalc.application.port.in.ListPricingOptionsUseCase;
import com.dstack.deliverycalc.application.port.in.PricingOptions;
import com.dstack.deliverycalc.application.port.out.HourlyRateRepository;
import com.dstack.deliverycalc.application.port.out.UrgencyOptionRepository;

public class PricingOptionsService implements ListPricingOptionsUseCase {

    private final HourlyRateRepository hourlyRates;
    private final UrgencyOptionRepository urgencyOptions;

    public PricingOptionsService(HourlyRateRepository hourlyRates, UrgencyOptionRepository urgencyOptions) {
        this.hourlyRates = hourlyRates;
        this.urgencyOptions = urgencyOptions;
    }

    @Override
    public PricingOptions pricingOptions() {
        var rate = hourlyRates.findActive()
                .orElseThrow(() -> new IllegalStateException(
                        "no active hourly rate — the database was not seeded"));
        return new PricingOptions(rate, urgencyOptions.findAllOrdered());
    }
}
