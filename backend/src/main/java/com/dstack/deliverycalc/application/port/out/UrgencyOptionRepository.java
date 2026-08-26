package com.dstack.deliverycalc.application.port.out;

import com.dstack.deliverycalc.domain.model.UrgencyOption;
import java.util.Optional;

public interface UrgencyOptionRepository {

    Optional<UrgencyOption> findByCode(String code);
}
