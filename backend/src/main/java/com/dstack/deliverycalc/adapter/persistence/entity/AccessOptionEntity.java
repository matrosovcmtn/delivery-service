package com.dstack.deliverycalc.adapter.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "access_option")
public class AccessOptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private String label;
    private long surchargeFeeMinor;
    private String currency;

    protected AccessOptionEntity() {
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

    public long getSurchargeFeeMinor() {
        return surchargeFeeMinor;
    }

    public String getCurrency() {
        return currency;
    }
}
