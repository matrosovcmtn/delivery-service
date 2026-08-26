package com.dstack.deliverycalc.adapter.persistence;

import com.dstack.deliverycalc.adapter.persistence.entity.AccessOptionEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaAccessOptionRepository extends JpaRepository<AccessOptionEntity, Long> {

    Optional<AccessOptionEntity> findByCode(String code);
}
