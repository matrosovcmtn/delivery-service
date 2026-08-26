package com.dstack.deliverycalc.application;

import com.dstack.deliverycalc.application.port.in.ListCitiesUseCase;
import com.dstack.deliverycalc.application.port.out.CityRepository;
import com.dstack.deliverycalc.domain.model.City;
import java.util.List;

public class CityService implements ListCitiesUseCase {

    private final CityRepository cities;

    public CityService(CityRepository cities) {
        this.cities = cities;
    }

    @Override
    public List<City> activeCities() {
        return cities.findAllActive();
    }
}
