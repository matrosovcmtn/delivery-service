package com.dstack.deliverycalc.domain.model;

import java.util.Objects;

/** One line of a quote breakdown. Amounts may be negative (rounding down). */
public record QuoteLine(QuoteLineType type, Money amount) {

    public QuoteLine {
        Objects.requireNonNull(type, "type must not be null");
        Objects.requireNonNull(amount, "amount must not be null");
    }
}
