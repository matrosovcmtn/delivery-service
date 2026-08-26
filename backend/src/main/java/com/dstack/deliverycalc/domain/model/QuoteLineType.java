package com.dstack.deliverycalc.domain.model;

/**
 * What a breakdown line stands for. Presentation labels live in the web
 * layer — the domain only states the meaning.
 */
public enum QuoteLineType {
    /** Route price: flat tariff, or base + distance × per-km rate. */
    ROUTE_BASE,
    /** Load size surcharge (zero for the light tier, but always listed). */
    LOAD_SIZE,
    /** Urgency effect: multiplier delta and/or flat surcharge. Omitted when zero. */
    URGENCY,
    /** Adjustment from rounding the total to the configured unit. Omitted when zero. */
    ROUNDING,
    /** Top-up to the minimum order price. Present only when the clamp fires. */
    MINIMUM_ORDER
}
