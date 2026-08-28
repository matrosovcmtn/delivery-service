package com.dstack.deliverycalc.adapter.web.dto;

import com.dstack.deliverycalc.application.port.in.PricingOptions;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Reference data for building a quote request")
public record PricingOptionsResponse(
        @Schema(description = "In-city rate per hour, in minor units", example = "200000")
        long ratePerHourMinor,
        @Schema(description = "Shortest billable in-city job", example = "2") int minimumHours,
        @Schema(example = "RSD") String currency,
        List<UrgencyOptionResponse> urgencyOptions) {

    @Schema(description = "An urgency choice offered to the client")
    public record UrgencyOptionResponse(
            @Schema(example = "SAME_DAY") String code,
            @Schema(example = "Срочная · сегодня") String label) {
    }

    public static PricingOptionsResponse from(PricingOptions options) {
        return new PricingOptionsResponse(
                options.hourlyRate().ratePerHour().amountMinor(),
                options.hourlyRate().minimumHours(),
                options.hourlyRate().ratePerHour().currency(),
                options.urgencyOptions().stream()
                        .map(o -> new UrgencyOptionResponse(o.code(), o.label()))
                        .toList());
    }
}
