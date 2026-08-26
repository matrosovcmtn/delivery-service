package com.dstack.deliverycalc.application.port.out;

import com.dstack.deliverycalc.domain.model.LoadSizeOption;
import java.util.Optional;

public interface LoadSizeOptionRepository {

    Optional<LoadSizeOption> findByCode(String code);
}
