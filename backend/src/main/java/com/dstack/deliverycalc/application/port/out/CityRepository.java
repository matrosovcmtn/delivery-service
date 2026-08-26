package com.dstack.deliverycalc.application.port.out;

import com.dstack.deliverycalc.domain.model.City;
import java.util.List;
import java.util.Optional;

public interface CityRepository {

    Optional<City> findActiveById(long id);

    List<City> findAllActive();
}
