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

        @Schema(description = "Optional district of the origin city", example = "5", nullable = true)
        Long originDistrictId,

        @Schema(description = "Optional district of the destination city", example = "13", nullable = true)
        Long destinationDistrictId,

        @NotBlank
        @Schema(description = "Load size category (kg/dimension bracket)", example = "MEDIUM",
                allowableValues = {"SMALL", "MEDIUM", "LARGE", "XLARGE"})
        String loadSizeCode,

        @NotBlank
        @Schema(description = "Crew: driver-loader only, or with an extra loader", example = "ONE",
                allowableValues = {"ONE", "TWO"})
        String crewCode,

        @NotBlank
        @Schema(description = "Access at the endpoints", example = "ELEVATOR",
                allowableValues = {"ELEVATOR", "STAIRS"})
        String accessCode,

        @NotBlank
        @Schema(description = "Urgency code", example = "STANDARD",
                allowableValues = {"STANDARD", "SAME_DAY"})
        String urgencyCode) {
}
