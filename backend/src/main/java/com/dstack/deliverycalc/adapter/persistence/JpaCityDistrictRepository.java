package com.dstack.deliverycalc.adapter.persistence;

import com.dstack.deliverycalc.adapter.persistence.entity.CityDistrictEntity;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaCityDistrictRepository extends JpaRepository<CityDistrictEntity, Long> {

    List<CityDistrictEntity> findByCityIdAndActiveTrueOrderBySurchargeFeeMinorAscNameAsc(long cityId);
}
