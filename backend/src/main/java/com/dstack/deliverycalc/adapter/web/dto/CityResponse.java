package com.dstack.deliverycalc.adapter.web.dto;

import com.dstack.deliverycalc.domain.model.City;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "A city the courier currently serves")
public record CityResponse(
        @Schema(example = "1") long id,
        @Schema(example = "Белград") String name,
        @Schema(example = "44.7866") double latitude,
        @Schema(example = "20.4489") double longitude) {

    public static CityResponse from(City city) {
        return new CityResponse(city.id(), city.name(), city.latitude(), city.longitude());
    }
}
