package com.dstack.deliverycalc.adapter.persistence;

import com.dstack.deliverycalc.adapter.persistence.entity.CrewOptionEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaCrewOptionRepository extends JpaRepository<CrewOptionEntity, Long> {

    Optional<CrewOptionEntity> findByCode(String code);
}
