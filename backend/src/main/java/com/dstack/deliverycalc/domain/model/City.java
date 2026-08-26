package com.dstack.deliverycalc.domain.model;

/** A location the courier can serve. Inactive cities stay in the data but are never offered. */
public record City(long id, String name, double latitude, double longitude, boolean active) {

    public City {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("city name must not be blank");
        }
        if (latitude < -90 || latitude > 90) {
            throw new IllegalArgumentException("latitude must be within [-90, 90], got: " + latitude);
        }
        if (longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("longitude must be within [-180, 180], got: " + longitude);
        }
    }
}
