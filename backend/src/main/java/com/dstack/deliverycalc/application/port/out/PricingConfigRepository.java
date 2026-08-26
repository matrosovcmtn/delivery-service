package com.dstack.deliverycalc.application.port.out;

import com.dstack.deliverycalc.domain.model.PricingConfig;

public interface PricingConfigRepository {

    /** The single global pricing configuration; its absence is a deployment error, not a user error. */
    PricingConfig get();
}
