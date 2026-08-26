package com.dstack.deliverycalc.adapter.persistence;

import com.dstack.deliverycalc.application.port.out.PricingConfigRepository;
import com.dstack.deliverycalc.domain.model.Money;
import com.dstack.deliverycalc.domain.model.PricingConfig;
import org.springframework.stereotype.Component;

@Component
class PricingConfigRepositoryAdapter implements PricingConfigRepository {

    private static final long CONFIG_ROW_ID = 1;

    private final JpaPricingConfigRepository jpa;

    PricingConfigRepositoryAdapter(JpaPricingConfigRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public PricingConfig get() {
        var entity = jpa.findById(CONFIG_ROW_ID)
                .orElseThrow(() -> new IllegalStateException(
                        "pricing_config row is missing — the database was not seeded"));
        String currency = entity.getCurrency();
        return new PricingConfig(
                entity.getRoadDistanceFactor(),
                new Money(entity.getGenericBaseFeeMinor(), currency),
                new Money(entity.getGenericPerKmRateMinor(), currency),
                new Money(entity.getRoundingUnitMinor(), currency),
                new Money(entity.getMinimumOrderMinor(), currency));
    }
}
