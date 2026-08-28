package com.dstack.deliverycalc.domain.model;

import java.util.Objects;

/**
 * The fixed fee for one ordered intercity pair. Same-city delivery is priced
 * hourly and has no tariff (SPEC §3), so both city ids are mandatory and the
 * fee never depends on distance.
 */
public record RouteTariff(long id, long originCityId, long destinationCityId, Money fee) {

    public RouteTariff {
        if (originCityId == destinationCityId) {
            throw new IllegalArgumentException("a route tariff must connect two different cities");
        }
        Objects.requireNonNull(fee, "fee must not be null");
        if (fee.isNegative()) {
            throw new IllegalArgumentException("fee must not be negative, got: " + fee.amountMinor());
        }
    }
}
