package com.dstack.deliverycalc.adapter.persistence;

import com.dstack.deliverycalc.adapter.persistence.entity.CityDistrictEntity;
import com.dstack.deliverycalc.application.port.out.DistrictRepository;
import com.dstack.deliverycalc.domain.model.District;
import com.dstack.deliverycalc.domain.model.Money;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class DistrictRepositoryAdapter implements DistrictRepository {

    private final JpaCityDistrictRepository jpa;

    DistrictRepositoryAdapter(JpaCityDistrictRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<District> findActiveById(long id) {
        return jpa.findById(id).filter(CityDistrictEntity::isActive).map(DistrictRepositoryAdapter::toDomain);
    }

    @Override
    public List<District> findActiveByCityId(long cityId) {
        return jpa.findByCityIdAndActiveTrueOrderBySurchargeFeeMinorAscNameAsc(cityId).stream()
                .map(DistrictRepositoryAdapter::toDomain)
                .toList();
    }

    static District toDomain(CityDistrictEntity entity) {
        return new District(entity.getId(), entity.getCityId(), entity.getName(),
                new Money(entity.getSurchargeFeeMinor(), entity.getCurrency()));
    }
}
