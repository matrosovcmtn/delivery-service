package com.dstack.deliverycalc.adapter.web.dto;

import com.dstack.deliverycalc.domain.model.District;
import com.dstack.deliverycalc.domain.model.Quote;
import com.dstack.deliverycalc.domain.model.QuoteLineType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "A computed price quote with its full breakdown")
public record QuoteResponse(
        @Schema(example = "Белград") String originCity,
        @Schema(example = "Нови-Сад") String destinationCity,
        @Schema(description = "Selected origin district name; null when none", example = "Врачар",
                nullable = true)
        String originDistrict,
        @Schema(description = "Selected destination district name; null when none", example = "Гроцка",
                nullable = true)
        String destinationDistrict,
        @Schema(description = "Approximate road distance in km; null for same-city delivery", example = "94")
        Long distanceKm,
        @Schema(example = "MEDIUM") String loadSizeCode,
        @Schema(example = "ONE") String crewCode,
        @Schema(example = "ELEVATOR") String accessCode,
        @Schema(example = "STANDARD") String urgencyCode,
        @Schema(example = "RSD") String currency,
        List<QuoteLineResponse> breakdown,
        @Schema(description = "Total in minor units (para, 1/100 RSD)", example = "480000")
        long totalAmountMinor) {

    public static QuoteResponse from(Quote quote) {
        List<QuoteLineResponse> breakdown = quote.breakdown().stream()
                .map(line -> new QuoteLineResponse(labelOf(line.type()), line.amount().amountMinor()))
                .toList();
        return new QuoteResponse(
                quote.origin().name(),
                quote.destination().name(),
                quote.originDistrict().map(District::name).orElse(null),
                quote.destinationDistrict().map(District::name).orElse(null),
                quote.distanceKm().orElse(null),
                quote.loadSize().code(),
                quote.crew().code(),
                quote.access().code(),
                quote.urgency().code(),
                quote.total().currency(),
                breakdown,
                quote.total().amountMinor());
    }

    private static String labelOf(QuoteLineType type) {
        return switch (type) {
            case ROUTE_BASE -> "База (маршрут)";
            case DISTRICT -> "Надбавка за район";
            case LOAD_SIZE -> "За объём груза";
            case CREW -> "Дополнительный грузчик";
            case ACCESS -> "Подъём без лифта";
            case URGENCY -> "Срочность";
            case ROUNDING -> "Округление";
            case MINIMUM_ORDER -> "Минимальная стоимость заказа";
        };
    }
}
