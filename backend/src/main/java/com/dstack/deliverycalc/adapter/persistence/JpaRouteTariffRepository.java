package com.dstack.deliverycalc.adapter.persistence;

import com.dstack.deliverycalc.adapter.persistence.entity.RouteTariffEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaRouteTariffRepository extends JpaRepository<RouteTariffEntity, Long> {

    Optional<RouteTariffEntity> findByOriginCityIdAndDestinationCityId(long originCityId, long destinationCityId);

    /** Same-city tariffs are stored with a null destination. */
    Optional<RouteTariffEntity> findByOriginCityIdAndDestinationCityIdIsNull(long originCityId);
}
