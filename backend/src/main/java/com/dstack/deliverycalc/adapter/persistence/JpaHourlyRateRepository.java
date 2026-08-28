package com.dstack.deliverycalc.adapter.persistence;

import com.dstack.deliverycalc.adapter.persistence.entity.HourlyRateEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaHourlyRateRepository extends JpaRepository<HourlyRateEntity, Long> {

    Optional<HourlyRateEntity> findFirstByActiveTrueOrderByIdAsc();
}
