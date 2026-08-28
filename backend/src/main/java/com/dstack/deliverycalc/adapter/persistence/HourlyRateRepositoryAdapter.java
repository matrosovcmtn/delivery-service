package com.dstack.deliverycalc.adapter.persistence;

import com.dstack.deliverycalc.application.port.out.HourlyRateRepository;
import com.dstack.deliverycalc.domain.model.HourlyRate;
import com.dstack.deliverycalc.domain.model.Money;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
class HourlyRateRepositoryAdapter implements HourlyRateRepository {

    private final JpaHourlyRateRepository jpa;

    HourlyRateRepositoryAdapter(JpaHourlyRateRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<HourlyRate> findActive() {
        return jpa.findFirstByActiveTrueOrderByIdAsc().map(entity -> new HourlyRate(
                entity.getId(),
                new Money(entity.getRatePerHourMinor(), entity.getCurrency()),
                entity.getMinimumHours()));
    }
}
