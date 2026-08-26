package com.dstack.deliverycalc.adapter.persistence;

import com.dstack.deliverycalc.adapter.persistence.entity.RouteTariffEntity;
import com.dstack.deliverycalc.application.port.out.TariffRepository;
import com.dstack.deliverycalc.domain.model.Money;
import com.dstack.deliverycalc.domain.model.RouteTariff;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class TariffRepositoryAdapter implements TariffRepository {

    private final JpaRouteTariffRepository jpa;

    TariffRepositoryAdapter(JpaRouteTariffRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<RouteTariff> findSameCity(long cityId) {
        return jpa.findByOriginCityIdAndDestinationCityIdIsNull(cityId).map(TariffRepositoryAdapter::toDomain);
    }

    @Override
    public Optional<RouteTariff> findBetween(long originCityId, long destinationCityId) {
        return jpa.findByOriginCityIdAndDestinationCityId(originCityId, destinationCityId)
                .map(TariffRepositoryAdapter::toDomain);
    }

    private static RouteTariff toDomain(RouteTariffEntity entity) {
        String currency = entity.getCurrency();
        return new RouteTariff(
                entity.getId(),
                entity.getOriginCityId(),
                Optional.ofNullable(entity.getDestinationCityId()),
                new Money(entity.getBaseFeeMinor(), currency),
                Optional.ofNullable(entity.getPerKmRateMinor()).map(rate -> new Money(rate, currency)));
    }
}
