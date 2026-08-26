package com.dstack.deliverycalc.adapter.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

/** Single-row table (id = 1) holding the global pricing parameters. */
@Entity
@Table(name = "pricing_config")
public class PricingConfigEntity {

    @Id
    private Long id;

    private BigDecimal roadDistanceFactor;
    private long genericBaseFeeMinor;
    private long genericPerKmRateMinor;
    private long roundingUnitMinor;
    private long minimumOrderMinor;
    private String currency;

    protected PricingConfigEntity() {
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getRoadDistanceFactor() {
        return roadDistanceFactor;
    }

    public long getGenericBaseFeeMinor() {
        return genericBaseFeeMinor;
    }

    public long getGenericPerKmRateMinor() {
        return genericPerKmRateMinor;
    }

    public long getRoundingUnitMinor() {
        return roundingUnitMinor;
    }

    public long getMinimumOrderMinor() {
        return minimumOrderMinor;
    }

    public String getCurrency() {
        return currency;
    }
}
