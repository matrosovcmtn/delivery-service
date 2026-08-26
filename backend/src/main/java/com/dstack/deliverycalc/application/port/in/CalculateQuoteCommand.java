package com.dstack.deliverycalc.application.port.in;

/** Input for a quote calculation, already syntactically valid (web-layer concern). */
public record CalculateQuoteCommand(long originCityId,
                                    long destinationCityId,
                                    String loadSizeCode,
                                    String urgencyCode) {
}
