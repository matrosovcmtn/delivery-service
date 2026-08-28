package com.dstack.deliverycalc.application.port.in;

public interface ListPricingOptionsUseCase {

    /**
     * The hourly terms and urgency choices currently in force. Clients read
     * the minimum hours from here instead of hardcoding it.
     */
    PricingOptions pricingOptions();
}
