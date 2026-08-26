package com.dstack.deliverycalc.adapter.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "One line of the price breakdown; all lines sum exactly to totalAmountMinor")
public record QuoteLineResponse(
        @Schema(example = "База (маршрут)") String label,
        @Schema(description = "Amount in minor units (para, 1/100 RSD); may be negative for rounding",
                example = "190400")
        long amountMinor) {
}
