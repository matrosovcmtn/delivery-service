package com.dstack.deliverycalc.domain;

import com.dstack.deliverycalc.domain.model.City;
import java.math.BigDecimal;

/**
 * Straight-line (haversine) distance corrected to an approximate road
 * distance by a configurable factor, rounded to whole kilometres — the same
 * granularity the quote breakdown shows to the client.
 */
public final class DistanceCalculator {

    private static final double EARTH_RADIUS_KM = 6371.0;

    public long roadDistanceKm(City origin, City destination, BigDecimal roadDistanceFactor) {
        if (origin.id() == destination.id()) {
            return 0;
        }
        return Math.round(haversineKm(origin, destination) * roadDistanceFactor.doubleValue());
    }

    double haversineKm(City a, City b) {
        double dLat = Math.toRadians(b.latitude() - a.latitude());
        double dLon = Math.toRadians(b.longitude() - a.longitude());
        double s = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(a.latitude())) * Math.cos(Math.toRadians(b.latitude()))
                * Math.pow(Math.sin(dLon / 2), 2);
        return EARTH_RADIUS_KM * 2 * Math.atan2(Math.sqrt(s), Math.sqrt(1 - s));
    }
}
