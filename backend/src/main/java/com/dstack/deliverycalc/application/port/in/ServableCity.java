package com.dstack.deliverycalc.application.port.in;

import com.dstack.deliverycalc.domain.model.City;
import com.dstack.deliverycalc.domain.model.District;
import java.util.List;

/** A servable city together with its selectable districts (may be empty). */
public record ServableCity(City city, List<District> districts) {

    public ServableCity {
        districts = List.copyOf(districts);
    }
}
