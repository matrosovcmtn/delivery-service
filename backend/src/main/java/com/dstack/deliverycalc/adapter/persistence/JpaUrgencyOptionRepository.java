package com.dstack.deliverycalc.adapter.persistence;

import com.dstack.deliverycalc.adapter.persistence.entity.UrgencyOptionEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaUrgencyOptionRepository extends JpaRepository<UrgencyOptionEntity, Long> {

    Optional<UrgencyOptionEntity> findByCode(String code);
}
