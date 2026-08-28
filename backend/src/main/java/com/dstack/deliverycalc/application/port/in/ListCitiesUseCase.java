package com.dstack.deliverycalc.application.port.in;

import com.dstack.deliverycalc.domain.model.City;
import java.util.List;

public interface ListCitiesUseCase {

    /** All cities currently offered to clients, ordered by name. */
    List<City> activeCities();
}
