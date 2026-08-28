package com.dstack.deliverycalc.domain.model;

/**
 * What a breakdown line stands for. Presentation labels live in the adapters —
 * the domain only states the meaning.
 */
public enum QuoteLineType {
    /** In-city work: hours × hourly rate. */
    HOURLY_WORK,
    /** Intercity delivery: the fixed fee for the city pair. */
    ROUTE_FEE,
    /** Urgency effect: multiplier delta and/or flat surcharge. Omitted when zero. */
    URGENCY,
    /** Adjustment from rounding the total to the configured unit. Omitted when zero. */
    ROUNDING,
    /** Top-up to the minimum order price. Present only when the clamp fires. */
    MINIMUM_ORDER
}
