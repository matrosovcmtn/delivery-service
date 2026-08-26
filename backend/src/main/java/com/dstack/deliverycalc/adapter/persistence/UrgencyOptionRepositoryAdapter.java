package com.dstack.deliverycalc.adapter.persistence;

import com.dstack.deliverycalc.application.port.out.UrgencyOptionRepository;
import com.dstack.deliverycalc.domain.model.Money;
import com.dstack.deliverycalc.domain.model.UrgencyOption;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class UrgencyOptionRepositoryAdapter implements UrgencyOptionRepository {

    private final JpaUrgencyOptionRepository jpa;

    UrgencyOptionRepositoryAdapter(JpaUrgencyOptionRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<UrgencyOption> findByCode(String code) {
        return jpa.findByCode(code).map(entity -> new UrgencyOption(
                entity.getId(),
                entity.getCode(),
                entity.getLabel(),
                Optional.ofNullable(entity.getMultiplier()),
                Optional.ofNullable(entity.getFlatSurchargeMinor())
                        .map(amount -> new Money(amount, entity.getCurrency()))));
    }
}
