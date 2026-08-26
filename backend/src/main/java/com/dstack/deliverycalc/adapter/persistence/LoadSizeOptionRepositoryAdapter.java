package com.dstack.deliverycalc.adapter.persistence;

import com.dstack.deliverycalc.application.port.out.LoadSizeOptionRepository;
import com.dstack.deliverycalc.domain.model.LoadSizeOption;
import com.dstack.deliverycalc.domain.model.Money;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class LoadSizeOptionRepositoryAdapter implements LoadSizeOptionRepository {

    private final JpaLoadSizeOptionRepository jpa;

    LoadSizeOptionRepositoryAdapter(JpaLoadSizeOptionRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<LoadSizeOption> findByCode(String code) {
        return jpa.findByCode(code).map(entity -> new LoadSizeOption(
                entity.getId(),
                entity.getCode(),
                entity.getLabel(),
                Optional.ofNullable(entity.getDescription()),
                new Money(entity.getSurchargeFeeMinor(), entity.getCurrency())));
    }
}
