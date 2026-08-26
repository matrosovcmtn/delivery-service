package com.dstack.deliverycalc.adapter.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "urgency_option")
public class UrgencyOptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private String label;
    private BigDecimal multiplier;
    private Long flatSurchargeMinor;
    private String currency;

    protected UrgencyOptionEntity() {
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    public BigDecimal getMultiplier() {
        return multiplier;
    }

    public Long getFlatSurchargeMinor() {
        return flatSurchargeMinor;
    }

    public String getCurrency() {
        return currency;
    }
}
