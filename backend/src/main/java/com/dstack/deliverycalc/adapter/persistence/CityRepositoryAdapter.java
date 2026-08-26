package com.dstack.deliverycalc.adapter.persistence;

import com.dstack.deliverycalc.adapter.persistence.entity.CityEntity;
import com.dstack.deliverycalc.application.port.out.CityRepository;
import com.dstack.deliverycalc.domain.model.City;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class CityRepositoryAdapter implements CityRepository {

    private final JpaCityRepository jpa;

    CityRepositoryAdapter(JpaCityRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<City> findActiveById(long id) {
        return jpa.findById(id).filter(CityEntity::isActive).map(CityRepositoryAdapter::toDomain);
    }

    @Override
    public List<City> findAllActive() {
        return jpa.findByActiveTrueOrderByName().stream().map(CityRepositoryAdapter::toDomain).toList();
    }

    static City toDomain(CityEntity entity) {
        return new City(entity.getId(), entity.getName(), entity.getLatitude(), entity.getLongitude(),
                entity.isActive());
    }
}
