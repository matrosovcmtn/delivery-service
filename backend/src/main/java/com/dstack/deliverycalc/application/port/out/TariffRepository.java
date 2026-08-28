package com.dstack.deliverycalc.application.port.out;

import com.dstack.deliverycalc.domain.model.RouteTariff;
import java.util.Optional;

public interface TariffRepository {

    /**
     * The tariff for an ordered intercity pair. Empty means the route is not
     * served — never a reason to fall back to a formula (SPEC §3).
     */
    Optional<RouteTariff> findBetween(long originCityId, long destinationCityId);
}
