package com.dstack.deliverycalc.adapter.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "hourly_rate")
public class HourlyRateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private long ratePerHourMinor;
    private int minimumHours;
    private String currency;
    private boolean active;

    protected HourlyRateEntity() {
    }

    public Long getId() {
        return id;
    }

    public long getRatePerHourMinor() {
        return ratePerHourMinor;
    }

    public int getMinimumHours() {
        return minimumHours;
    }

    public String getCurrency() {
        return currency;
    }

    public boolean isActive() {
        return active;
    }
}
