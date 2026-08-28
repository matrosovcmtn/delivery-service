package com.dstack.deliverycalc.adapter.web.dto;

import com.dstack.deliverycalc.domain.model.Quote;
import com.dstack.deliverycalc.domain.model.QuoteLineType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "A computed price quote with its full breakdown")
public record QuoteResponse(
        @Schema(example = "Белград") String originCity,
        @Schema(example = "Нови-Сад") String destinationCity,
        @Schema(description = "Hours billed; null for intercity routes", example = "3", nullable = true)
        Integer estimatedHours,
        @Schema(description = "Approximate road distance in km; null for same-city delivery. "
                + "Informational only — no pricing step reads it.", example = "94", nullable = true)
        Long distanceKm,
        @Schema(example = "STANDARD") String urgencyCode,
        @Schema(example = "RSD") String currency,
        List<QuoteLineResponse> breakdown,
        @Schema(description = "Total in minor units (para, 1/100 RSD)", example = "600000")
        long totalAmountMinor) {

    public static QuoteResponse from(Quote quote) {
        List<QuoteLineResponse> breakdown = quote.breakdown().stream()
                .map(line -> new QuoteLineResponse(labelOf(line.type()), line.amount().amountMinor()))
                .toList();
        return new QuoteResponse(
                quote.origin().name(),
                quote.destination().name(),
                quote.estimatedHours().isPresent() ? quote.estimatedHours().getAsInt() : null,
                quote.distanceKm().orElse(null),
                quote.urgency().code(),
                quote.total().currency(),
                breakdown,
                quote.total().amountMinor());
    }

    private static String labelOf(QuoteLineType type) {
        return switch (type) {
            case HOURLY_WORK -> "Работа курьера";
            case ROUTE_FEE -> "Межгородская подача";
            case URGENCY -> "Срочность";
            case ROUNDING -> "Округление";
            case MINIMUM_ORDER -> "Минимальная стоимость заказа";
        };
    }
}
