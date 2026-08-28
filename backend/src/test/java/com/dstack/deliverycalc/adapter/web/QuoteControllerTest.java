package com.dstack.deliverycalc.adapter.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dstack.deliverycalc.application.InvalidQuoteRequestException;
import com.dstack.deliverycalc.application.port.in.CalculateQuoteUseCase;
import com.dstack.deliverycalc.domain.model.City;
import com.dstack.deliverycalc.domain.model.Money;
import com.dstack.deliverycalc.domain.model.Quote;
import com.dstack.deliverycalc.domain.model.QuoteLine;
import com.dstack.deliverycalc.domain.model.QuoteLineType;
import com.dstack.deliverycalc.domain.model.UrgencyOption;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = QuoteController.class,
        properties = "app.cors.allowed-origins=http://localhost:5173")
class QuoteControllerTest {

    private static final String SAME_CITY_REQUEST = """
            { "originCityId": 1, "destinationCityId": 1,
              "estimatedHours": 3, "urgencyCode": "STANDARD" }""";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CalculateQuoteUseCase calculateQuote;

    @Test
    void returnsTheHourlyQuoteJson() throws Exception {
        when(calculateQuote.calculate(any())).thenReturn(hourlyQuote());

        mockMvc.perform(post("/api/v1/quotes").contentType(MediaType.APPLICATION_JSON)
                        .content(SAME_CITY_REQUEST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.originCity").value("Белград"))
                .andExpect(jsonPath("$.destinationCity").value("Белград"))
                .andExpect(jsonPath("$.estimatedHours").value(3))
                .andExpect(jsonPath("$.distanceKm").value((Object) null))
                .andExpect(jsonPath("$.urgencyCode").value("STANDARD"))
                .andExpect(jsonPath("$.currency").value("RSD"))
                .andExpect(jsonPath("$.breakdown[0].label").value("Работа курьера"))
                .andExpect(jsonPath("$.breakdown[0].amountMinor").value(600000))
                .andExpect(jsonPath("$.totalAmountMinor").value(600000))
                .andExpect(jsonPath("$.loadSizeCode").doesNotExist());
    }

    @Test
    void returnsTheIntercityQuoteJson() throws Exception {
        when(calculateQuote.calculate(any())).thenReturn(intercityQuote());

        mockMvc.perform(post("/api/v1/quotes").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "originCityId": 1, "destinationCityId": 2, "urgencyCode": "SAME_DAY" }"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estimatedHours").value((Object) null))
                .andExpect(jsonPath("$.distanceKm").value(94))
                .andExpect(jsonPath("$.breakdown[0].label").value("Межгородская подача"))
                .andExpect(jsonPath("$.breakdown[1].label").value("Срочность"))
                .andExpect(jsonPath("$.totalAmountMinor").value(600000));
    }

    @Test
    void hoursBelowTheMinimumBecomeA422ProblemDetail() throws Exception {
        when(calculateQuote.calculate(any())).thenThrow(
                new InvalidQuoteRequestException("estimatedHours", "must be at least 2"));

        mockMvc.perform(post("/api/v1/quotes").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "originCityId": 1, "destinationCityId": 1,
                                  "estimatedHours": 1, "urgencyCode": "STANDARD" }"""))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors[0].field").value("estimatedHours"))
                .andExpect(jsonPath("$.errors[0].message").value("must be at least 2"));
    }

    @Test
    void anUnservedRouteBecomesA422ProblemDetail() throws Exception {
        when(calculateQuote.calculate(any())).thenThrow(new InvalidQuoteRequestException(
                "destinationCityId", "route Белград → Ниш is not served"));

        mockMvc.perform(post("/api/v1/quotes").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "originCityId": 1, "destinationCityId": 3, "urgencyCode": "STANDARD" }"""))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errors[0].field").value("destinationCityId"))
                .andExpect(jsonPath("$.errors[0].message").value("route Белград → Ниш is not served"));
    }

    @Test
    void missingRequiredFieldBecomesA422ProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/quotes").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "originCityId": 1, "estimatedHours": 3, "urgencyCode": "STANDARD" }"""))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors[0].field").value("destinationCityId"));
    }

    @Test
    void nonPositiveHoursAreRejectedByBeanValidation() throws Exception {
        mockMvc.perform(post("/api/v1/quotes").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "originCityId": 1, "destinationCityId": 1,
                                  "estimatedHours": 0, "urgencyCode": "STANDARD" }"""))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.errors[0].field").value("estimatedHours"));
    }

    private static Quote hourlyQuote() {
        var belgrade = new City(1, "Белград", 44.7866, 20.4489, true);
        return new Quote(belgrade, belgrade, OptionalInt.of(3), Optional.empty(), standard(),
                List.of(new QuoteLine(QuoteLineType.HOURLY_WORK, rsd(600000))),
                rsd(600000));
    }

    private static Quote intercityQuote() {
        return new Quote(
                new City(1, "Белград", 44.7866, 20.4489, true),
                new City(2, "Нови-Сад", 45.2671, 19.8335, true),
                OptionalInt.empty(), Optional.of(94L),
                new UrgencyOption(2, "SAME_DAY", "Срочная", Optional.empty(), Optional.of(rsd(50000))),
                List.of(new QuoteLine(QuoteLineType.ROUTE_FEE, rsd(550000)),
                        new QuoteLine(QuoteLineType.URGENCY, rsd(50000))),
                rsd(600000));
    }

    private static UrgencyOption standard() {
        return new UrgencyOption(1, "STANDARD", "Обычная", Optional.empty(), Optional.empty());
    }

    private static Money rsd(long amountMinor) {
        return new Money(amountMinor, "RSD");
    }
}
