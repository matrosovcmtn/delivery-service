package com.dstack.deliverycalc.adapter.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Input for a price quote calculation")
public record QuoteRequest(
        @NotNull
        @Schema(description = "Id of an active origin city", example = "1")
        Long originCityId,

        @NotNull
        @Schema(description = "Id of an active destination city; may equal the origin for same-city delivery",
                example = "2")
        Long destinationCityId,

        @NotBlank
        @Schema(description = "Load size code, estimated by eye", example = "LIGHT",
                allowableValues = {"LIGHT", "HEAVY"})
        String loadSizeCode,

        @NotBlank
        @Schema(description = "Urgency code", example = "STANDARD",
                allowableValues = {"STANDARD", "SAME_DAY"})
        String urgencyCode) {
}
