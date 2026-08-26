package com.dstack.deliverycalc.adapter.web.dto;

import com.dstack.deliverycalc.application.port.in.ServableCity;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "A city the courier currently serves")
public record CityResponse(
        @Schema(example = "1") long id,
        @Schema(example = "Белград") String name,
        @Schema(example = "44.7866") double latitude,
        @Schema(example = "20.4489") double longitude,
        @Schema(description = "Selectable districts; empty when the city has none") List<DistrictResponse> districts) {

    public static CityResponse from(ServableCity servable) {
        return new CityResponse(
                servable.city().id(),
                servable.city().name(),
                servable.city().latitude(),
                servable.city().longitude(),
                servable.districts().stream().map(DistrictResponse::from).toList());
    }
}
