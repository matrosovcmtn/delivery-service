package com.dstack.deliverycalc.adapter.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Schema(description = "Input for a price quote calculation")
public record QuoteRequest(
        @NotNull
        @Schema(description = "Id of an active origin city", example = "1")
        Long originCityId,

        @NotNull
        @Schema(description = "Id of an active destination city; may equal the origin for same-city delivery",
                example = "1")
        Long destinationCityId,

        @Positive
        @Schema(description = "Hours of courier time — required when origin and destination are the same city, "
                + "and must be at least the configured minimum. Ignored for intercity routes.",
                example = "3", nullable = true)
        Integer estimatedHours,

        @NotBlank
        @Schema(description = "Urgency code", example = "STANDARD",
                allowableValues = {"STANDARD", "SAME_DAY"})
        String urgencyCode) {
}
