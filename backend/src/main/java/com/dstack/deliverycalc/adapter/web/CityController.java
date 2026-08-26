package com.dstack.deliverycalc.adapter.web;

import com.dstack.deliverycalc.adapter.web.dto.CityResponse;
import com.dstack.deliverycalc.application.port.in.ListCitiesUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cities")
@Tag(name = "Cities")
public class CityController {

    private final ListCitiesUseCase listCities;

    public CityController(ListCitiesUseCase listCities) {
        this.listCities = listCities;
    }

    @GetMapping
    @Operation(summary = "List servable cities",
            description = "Cities the courier currently serves; inactive cities are never returned.")
    public List<CityResponse> cities() {
        return listCities.activeCities().stream().map(CityResponse::from).toList();
    }
}
