package com.dstack.deliverycalc.application.port.out;

import com.dstack.deliverycalc.domain.model.AccessOption;
import java.util.Optional;

public interface AccessOptionRepository {

    Optional<AccessOption> findByCode(String code);
}
