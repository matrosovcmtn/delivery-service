package com.dstack.deliverycalc.application.port.in;

import com.dstack.deliverycalc.application.InvalidQuoteRequestException;
import com.dstack.deliverycalc.domain.model.Quote;

public interface CalculateQuoteUseCase {

    /**
     * Computes a price quote. Nothing is persisted.
     *
     * @throws InvalidQuoteRequestException if a referenced city is unknown or
     *         inactive, or a load-size/urgency code is unknown
     */
    Quote calculate(CalculateQuoteCommand command);
}
