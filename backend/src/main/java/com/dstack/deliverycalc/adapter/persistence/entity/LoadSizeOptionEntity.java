package com.dstack.deliverycalc.adapter.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "load_size_option")
public class LoadSizeOptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private String label;
    private String description;
    private long surchargeFeeMinor;
    private String currency;

    protected LoadSizeOptionEntity() {
    }

    public String getDescription() {
        return description;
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
