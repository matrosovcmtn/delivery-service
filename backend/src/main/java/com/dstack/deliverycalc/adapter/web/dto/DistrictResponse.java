package com.dstack.deliverycalc.adapter.web.dto;

import com.dstack.deliverycalc.domain.model.District;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "A selectable district of a city with its remoteness surcharge")
public record DistrictResponse(
        @Schema(example = "13") long id,
        @Schema(example = "Гроцка") String name,
        @Schema(description = "Surcharge in minor units (para)", example = "110000") long surchargeAmountMinor) {

    public static DistrictResponse from(District district) {
        return new DistrictResponse(district.id(), district.name(), district.surcharge().amountMinor());
    }
}
