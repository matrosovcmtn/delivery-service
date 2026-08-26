package com.dstack.deliverycalc.adapter.persistence;

import com.dstack.deliverycalc.application.port.out.AccessOptionRepository;
import com.dstack.deliverycalc.domain.model.AccessOption;
import com.dstack.deliverycalc.domain.model.Money;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class AccessOptionRepositoryAdapter implements AccessOptionRepository {

    private final JpaAccessOptionRepository jpa;

    AccessOptionRepositoryAdapter(JpaAccessOptionRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<AccessOption> findByCode(String code) {
        return jpa.findByCode(code).map(entity -> new AccessOption(
                entity.getId(),
                entity.getCode(),
                entity.getLabel(),
                new Money(entity.getSurchargeFeeMinor(), entity.getCurrency())));
    }
}
