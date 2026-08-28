package com.dstack.deliverycalc.application.port.in;

import com.dstack.deliverycalc.domain.model.HourlyRate;
import com.dstack.deliverycalc.domain.model.UrgencyOption;
import java.util.List;

/** Reference data a client needs to build a quote form: the hourly terms and the urgency choices. */
public record PricingOptions(HourlyRate hourlyRate, List<UrgencyOption> urgencyOptions) {

    public PricingOptions {
        urgencyOptions = List.copyOf(urgencyOptions);
    }
}
