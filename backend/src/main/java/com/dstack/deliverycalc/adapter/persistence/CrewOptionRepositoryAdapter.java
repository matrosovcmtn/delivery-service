package com.dstack.deliverycalc.adapter.persistence;

import com.dstack.deliverycalc.application.port.out.CrewOptionRepository;
import com.dstack.deliverycalc.domain.model.CrewOption;
import com.dstack.deliverycalc.domain.model.Money;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class CrewOptionRepositoryAdapter implements CrewOptionRepository {

    private final JpaCrewOptionRepository jpa;

    CrewOptionRepositoryAdapter(JpaCrewOptionRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<CrewOption> findByCode(String code) {
        return jpa.findByCode(code).map(entity -> new CrewOption(
                entity.getId(),
                entity.getCode(),
                entity.getLabel(),
                new Money(entity.getSurchargeFeeMinor(), entity.getCurrency())));
    }
}
