package com.dstack.deliverycalc.application.port.out;

import com.dstack.deliverycalc.domain.model.CrewOption;
import java.util.Optional;

public interface CrewOptionRepository {

    Optional<CrewOption> findByCode(String code);
}
