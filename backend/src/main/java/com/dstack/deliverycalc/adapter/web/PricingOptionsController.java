package com.dstack.deliverycalc.adapter.web;

import com.dstack.deliverycalc.adapter.web.dto.PricingOptionsResponse;
import com.dstack.deliverycalc.application.port.in.ListPricingOptionsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/pricing-options")
@Tag(name = "Pricing options")
public class PricingOptionsController {

    private final ListPricingOptionsUseCase listPricingOptions;

    public PricingOptionsController(ListPricingOptionsUseCase listPricingOptions) {
        this.listPricingOptions = listPricingOptions;
    }

    @GetMapping
    @Operation(summary = "Hourly terms and urgency choices",
            description = "Reference data for building a quote form: the in-city hourly rate, the minimum "
                    + "billable hours and the urgency options. Clients read the minimum from here rather "
                    + "than hardcoding it.")
    public PricingOptionsResponse pricingOptions() {
        return PricingOptionsResponse.from(listPricingOptions.pricingOptions());
    }
}
