package com.dstack.deliverycalc.application;

import com.dstack.deliverycalc.application.port.in.ListCitiesUseCase;
import com.dstack.deliverycalc.application.port.in.ServableCity;
import com.dstack.deliverycalc.application.port.out.CityRepository;
import com.dstack.deliverycalc.application.port.out.DistrictRepository;
import java.util.List;

public class CityService implements ListCitiesUseCase {

    private final CityRepository cities;
    private final DistrictRepository districts;

    public CityService(CityRepository cities, DistrictRepository districts) {
        this.cities = cities;
        this.districts = districts;
    }

    @Override
    public List<ServableCity> activeCities() {
        return cities.findAllActive().stream()
                .map(city -> new ServableCity(city, districts.findActiveByCityId(city.id())))
                .toList();
    }
}
