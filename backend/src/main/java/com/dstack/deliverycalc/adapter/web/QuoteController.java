package com.dstack.deliverycalc.adapter.web;

import com.dstack.deliverycalc.adapter.web.dto.QuoteRequest;
import com.dstack.deliverycalc.adapter.web.dto.QuoteResponse;
import com.dstack.deliverycalc.application.port.in.CalculateQuoteCommand;
import com.dstack.deliverycalc.application.port.in.CalculateQuoteUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Optional;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/quotes")
@Tag(name = "Quotes")
public class QuoteController {

    private final CalculateQuoteUseCase calculateQuote;

    public QuoteController(CalculateQuoteUseCase calculateQuote) {
        this.calculateQuote = calculateQuote;
    }

    @PostMapping
    @Operation(summary = "Compute a delivery price quote",
            description = "Pure calculation — nothing is stored. The breakdown lines always sum exactly "
                    + "to totalAmountMinor, including the rounding adjustment and the minimum-order top-up.")
    @ApiResponse(responseCode = "200", description = "Quote computed")
    @ApiResponse(responseCode = "422", description = "Unknown/inactive city or unknown option code",
            content = @Content(mediaType = "application/problem+json",
                    schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ProblemDetail.class)))
    public QuoteResponse quote(@Valid @RequestBody QuoteRequest request) {
        var command = new CalculateQuoteCommand(
                request.originCityId(),
                request.destinationCityId(),
                Optional.ofNullable(request.originDistrictId()),
                Optional.ofNullable(request.destinationDistrictId()),
                request.loadSizeCode(),
                request.crewCode(),
                request.accessCode(),
                request.urgencyCode());
        return QuoteResponse.from(calculateQuote.calculate(command));
    }
}
