package com.dstack.deliverycalc.application.port.in;

import java.util.List;

public interface ListCitiesUseCase {

    /** All cities currently offered to clients (with their districts), ordered by name. */
    List<ServableCity> activeCities();
}
