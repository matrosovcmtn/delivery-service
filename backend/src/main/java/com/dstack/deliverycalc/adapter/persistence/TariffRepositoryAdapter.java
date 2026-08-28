package com.dstack.deliverycalc.adapter.persistence;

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
    public Optional<RouteTariff> findBetween(long originCityId, long destinationCityId) {
        return jpa.findByOriginCityIdAndDestinationCityId(originCityId, destinationCityId)
                .map(entity -> new RouteTariff(
                        entity.getId(),
                        entity.getOriginCityId(),
                        entity.getDestinationCityId(),
                        new Money(entity.getFeeMinor(), entity.getCurrency())));
    }
}
