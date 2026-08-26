package com.dstack.deliverycalc.adapter.persistence;

import com.dstack.deliverycalc.adapter.persistence.entity.LoadSizeOptionEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaLoadSizeOptionRepository extends JpaRepository<LoadSizeOptionEntity, Long> {

    Optional<LoadSizeOptionEntity> findByCode(String code);
}
