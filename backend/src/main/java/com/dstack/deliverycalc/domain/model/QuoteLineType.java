package com.dstack.deliverycalc.domain.model;

/**
 * What a breakdown line stands for. Presentation labels live in the web
 * layer — the domain only states the meaning.
 */
public enum QuoteLineType {
    /** Route price: flat tariff, or base + distance × per-km rate. */
    ROUTE_BASE,
    /** District remoteness surcharge — max of the selected endpoints. Omitted when zero. */
    DISTRICT,
    /** Load size surcharge (zero for the smallest category, but always listed). */
    LOAD_SIZE,
    /** Extra loader surcharge. Omitted when zero. */
    CREW,
    /** No-elevator carry surcharge. Omitted when zero. */
    ACCESS,
    /** Urgency effect: multiplier delta and/or flat surcharge. Omitted when zero. */
    URGENCY,
    /** Adjustment from rounding the total to the configured unit. Omitted when zero. */
    ROUNDING,
    /** Top-up to the minimum order price. Present only when the clamp fires. */
    MINIMUM_ORDER
}
