package com.dstack.deliverycalc.application.port.out;

import com.dstack.deliverycalc.domain.model.HourlyRate;
import java.util.Optional;

public interface HourlyRateRepository {

    /** The rate in force for in-city work; absent only if the data was never seeded. */
    Optional<HourlyRate> findActive();
}
