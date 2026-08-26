package com.dstack.deliverycalc.application.port.out;

import com.dstack.deliverycalc.domain.model.RouteTariff;
import java.util.Optional;

public interface TariffRepository {

    /** The tariff for delivery within one city, if a specific one exists. */
    Optional<RouteTariff> findSameCity(long cityId);

    /** The tariff for an ordered intercity pair, if a specific one exists. */
    Optional<RouteTariff> findBetween(long originCityId, long destinationCityId);
}
