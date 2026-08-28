package com.dstack.deliverycalc.domain;

import com.dstack.deliverycalc.domain.model.City;
import com.dstack.deliverycalc.domain.model.HourlyRate;
import com.dstack.deliverycalc.domain.model.PricingConfig;
import com.dstack.deliverycalc.domain.model.RouteTariff;
import com.dstack.deliverycalc.domain.model.UrgencyOption;
import java.util.Objects;

/**
 * Everything the calculator needs for one quote, already resolved and
 * validated by the application layer. Exactly one pricing branch is
 * supplied: hourly work for a same-city job, or a route tariff for an
 * intercity one — the two factory methods make that impossible to get wrong.
 */
public final class PricingInput {

    private final City origin;
    private final City destination;
    private final HourlyRate hourlyRate;
    private final int estimatedHours;
    private final RouteTariff routeTariff;
    private final long distanceKm;
    private final UrgencyOption urgency;
    private final PricingConfig config;

    private PricingInput(City origin, City destination,
                         HourlyRate hourlyRate, int estimatedHours,
                         RouteTariff routeTariff, long distanceKm,
                         UrgencyOption urgency, PricingConfig config) {
        this.origin = origin;
        this.destination = destination;
        this.hourlyRate = hourlyRate;
        this.estimatedHours = estimatedHours;
        this.routeTariff = routeTariff;
        this.distanceKm = distanceKm;
        this.urgency = urgency;
        this.config = config;
    }

    /** An in-city job: priced as hours × rate. */
    public static PricingInput hourly(City city, HourlyRate rate, int estimatedHours,
                                      UrgencyOption urgency, PricingConfig config) {
        Objects.requireNonNull(city, "city must not be null");
        Objects.requireNonNull(rate, "rate must not be null");
        Objects.requireNonNull(urgency, "urgency must not be null");
        Objects.requireNonNull(config, "config must not be null");
        if (estimatedHours < rate.minimumHours()) {
            throw new IllegalArgumentException(
                    "estimatedHours %d is below the minimum %d".formatted(estimatedHours, rate.minimumHours()));
        }
        return new PricingInput(city, city, rate, estimatedHours, null, 0, urgency, config);
    }

    /** An intercity job: priced by the tariff for the pair; distance is informational. */
    public static PricingInput intercity(City origin, City destination, RouteTariff tariff,
                                         long distanceKm, UrgencyOption urgency, PricingConfig config) {
        Objects.requireNonNull(origin, "origin must not be null");
        Objects.requireNonNull(destination, "destination must not be null");
        Objects.requireNonNull(tariff, "tariff must not be null");
        Objects.requireNonNull(urgency, "urgency must not be null");
        Objects.requireNonNull(config, "config must not be null");
        if (origin.id() == destination.id()) {
            throw new IllegalArgumentException("an intercity quote needs two different cities");
        }
        if (distanceKm < 0) {
            throw new IllegalArgumentException("distanceKm must not be negative, got: " + distanceKm);
        }
        return new PricingInput(origin, destination, null, 0, tariff, distanceKm, urgency, config);
    }

    public boolean isHourly() {
        return hourlyRate != null;
    }

    public City origin() {
        return origin;
    }

    public City destination() {
        return destination;
    }

    public HourlyRate hourlyRate() {
        return hourlyRate;
    }

    public int estimatedHours() {
        return estimatedHours;
    }

    public RouteTariff routeTariff() {
        return routeTariff;
    }

    public long distanceKm() {
        return distanceKm;
    }

    public UrgencyOption urgency() {
        return urgency;
    }

    public PricingConfig config() {
        return config;
    }
}
