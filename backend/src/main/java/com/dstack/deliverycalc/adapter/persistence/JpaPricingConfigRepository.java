package com.dstack.deliverycalc.adapter.persistence;

import com.dstack.deliverycalc.adapter.persistence.entity.PricingConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaPricingConfigRepository extends JpaRepository<PricingConfigEntity, Long> {
}
