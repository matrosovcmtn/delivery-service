package com.dstack.deliverycalc.application.port.out;

import com.dstack.deliverycalc.domain.model.District;
import java.util.List;
import java.util.Optional;

public interface DistrictRepository {

    Optional<District> findActiveById(long id);

    List<District> findActiveByCityId(long cityId);
}
