package com.dstack.deliverycalc.domain;

import com.dstack.deliverycalc.domain.model.AccessOption;
import com.dstack.deliverycalc.domain.model.City;
import com.dstack.deliverycalc.domain.model.CrewOption;
import com.dstack.deliverycalc.domain.model.District;
import com.dstack.deliverycalc.domain.model.LoadSizeOption;
import com.dstack.deliverycalc.domain.model.PricingConfig;
import com.dstack.deliverycalc.domain.model.RouteTariff;
import com.dstack.deliverycalc.domain.model.UrgencyOption;
import java.util.Objects;
import java.util.Optional;

/** Everything the calculator needs for one quote, already resolved from data. */
public record PricingInput(City origin,
                           City destination,
                           Optional<RouteTariff> routeTariff,
                           long distanceKm,
                           Optional<District> originDistrict,
                           Optional<District> destinationDistrict,
                           LoadSizeOption loadSize,
                           CrewOption crew,
                           AccessOption access,
                           UrgencyOption urgency,
                           PricingConfig config) {

    public PricingInput {
        Objects.requireNonNull(origin, "origin must not be null");
        Objects.requireNonNull(destination, "destination must not be null");
        Objects.requireNonNull(routeTariff, "routeTariff must not be null");
        Objects.requireNonNull(originDistrict, "originDistrict must not be null");
        Objects.requireNonNull(destinationDistrict, "destinationDistrict must not be null");
        Objects.requireNonNull(loadSize, "loadSize must not be null");
        Objects.requireNonNull(crew, "crew must not be null");
        Objects.requireNonNull(access, "access must not be null");
        Objects.requireNonNull(urgency, "urgency must not be null");
        Objects.requireNonNull(config, "config must not be null");
        if (distanceKm < 0) {
            throw new IllegalArgumentException("distanceKm must not be negative, got: " + distanceKm);
        }
    }
}
