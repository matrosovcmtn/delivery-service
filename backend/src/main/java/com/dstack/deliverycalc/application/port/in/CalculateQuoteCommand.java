package com.dstack.deliverycalc.application.port.in;

import java.util.OptionalInt;

/**
 * Input for a quote calculation, already syntactically valid (web-layer
 * concern). {@code estimatedHours} is required for a same-city job and
 * ignored for an intercity one — the service enforces that, since the
 * minimum comes from the database.
 */
public record CalculateQuoteCommand(long originCityId,
                                    long destinationCityId,
                                    OptionalInt estimatedHours,
                                    String urgencyCode) {
}
