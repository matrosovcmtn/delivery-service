package com.dstack.deliverycalc.adapter.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Foreign keys are mapped as plain ids on purpose: these are flat lookup
 * rows read for a calculation, not an object graph worth navigating.
 */
@Entity
@Table(name = "route_tariff")
public class RouteTariffEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long originCityId;
    private Long destinationCityId;
    private long baseFeeMinor;
    private Long perKmRateMinor;
    private String currency;

    protected RouteTariffEntity() {
    }

    public Long getId() {
        return id;
    }

    public Long getOriginCityId() {
        return originCityId;
    }

    public Long getDestinationCityId() {
        return destinationCityId;
    }

    public long getBaseFeeMinor() {
        return baseFeeMinor;
    }

    public Long getPerKmRateMinor() {
        return perKmRateMinor;
    }

    public String getCurrency() {
        return currency;
    }
}
