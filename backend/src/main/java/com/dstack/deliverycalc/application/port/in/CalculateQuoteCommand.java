package com.dstack.deliverycalc.application.port.in;

import java.util.Optional;

/** Input for a quote calculation, already syntactically valid (web-layer concern). */
public record CalculateQuoteCommand(long originCityId,
                                    long destinationCityId,
                                    Optional<Long> originDistrictId,
                                    Optional<Long> destinationDistrictId,
                                    String loadSizeCode,
                                    String crewCode,
                                    String accessCode,
                                    String urgencyCode) {
}
