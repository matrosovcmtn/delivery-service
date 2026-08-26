package com.dstack.deliverycalc.adapter.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.dstack.deliverycalc.application.InvalidQuoteRequestException;
import com.dstack.deliverycalc.application.port.in.CalculateQuoteUseCase;
import com.dstack.deliverycalc.domain.model.AccessOption;
import com.dstack.deliverycalc.domain.model.City;
import com.dstack.deliverycalc.domain.model.CrewOption;
import com.dstack.deliverycalc.domain.model.District;
import com.dstack.deliverycalc.domain.model.LoadSizeOption;
import com.dstack.deliverycalc.domain.model.Money;
import com.dstack.deliverycalc.domain.model.Quote;
import com.dstack.deliverycalc.domain.model.QuoteLine;
import com.dstack.deliverycalc.domain.model.QuoteLineType;
import com.dstack.deliverycalc.domain.model.UrgencyOption;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = QuoteController.class,
        properties = "app.cors.allowed-origins=http://localhost:5173")
class QuoteControllerTest {

    private static final String VALID_REQUEST = """
            { "originCityId": 1, "destinationCityId": 2,
              "loadSizeCode": "SMALL", "crewCode": "ONE",
              "accessCode": "ELEVATOR", "urgencyCode": "STANDARD" }""";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CalculateQuoteUseCase calculateQuote;

    @Test
    void returnsTheContractQuoteJson() throws Exception {
        when(calculateQuote.calculate(any())).thenReturn(intercityQuote());

        mockMvc.perform(post("/api/v1/quotes").contentType(MediaType.APPLICATION_JSON).content(VALID_REQUEST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.originCity").value("Белград"))
                .andExpect(jsonPath("$.destinationCity").value("Нови-Сад"))
                .andExpect(jsonPath("$.distanceKm").value(94))
                .andExpect(jsonPath("$.loadSizeCode").value("SMALL"))
                .andExpect(jsonPath("$.crewCode").value("ONE"))
                .andExpect(jsonPath("$.accessCode").value("ELEVATOR"))
                .andExpect(jsonPath("$.urgencyCode").value("STANDARD"))
                .andExpect(jsonPath("$.currency").value("RSD"))
                .andExpect(jsonPath("$.breakdown[0].label").value("База (маршрут)"))
                .andExpect(jsonPath("$.breakdown[0].amountMinor").value(479000))
                .andExpect(jsonPath("$.breakdown[1].label").value("За объём груза"))
                .andExpect(jsonPath("$.breakdown[2].label").value("Округление"))
                .andExpect(jsonPath("$.totalAmountMinor").value(480000));
    }

    @Test
    void reportsSelectedDistrictsAndItsBreakdownLine() throws Exception {
        when(calculateQuote.calculate(any())).thenReturn(sameCityWithDistrictsQuote());

        mockMvc.perform(post("/api/v1/quotes").contentType(MediaType.APPLICATION_JSON).content(VALID_REQUEST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.distanceKm").value((Object) null))
                .andExpect(jsonPath("$.originDistrict").value("Врачар"))
                .andExpect(jsonPath("$.destinationDistrict").value("Гроцка"))
                .andExpect(jsonPath("$.breakdown[1].label").value("Надбавка за район"))
                .andExpect(jsonPath("$.breakdown[1].amountMinor").value(110000));
    }

    @Test
    void unknownCityBecomesA422ProblemDetail() throws Exception {
        when(calculateQuote.calculate(any())).thenThrow(
                new InvalidQuoteRequestException("destinationCityId", "must reference an active city"));

        mockMvc.perform(post("/api/v1/quotes").contentType(MediaType.APPLICATION_JSON).content(VALID_REQUEST))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.status").value(422))
                .andExpect(jsonPath("$.detail").value("destinationCityId must reference an active city"))
                .andExpect(jsonPath("$.errors[0].field").value("destinationCityId"))
                .andExpect(jsonPath("$.errors[0].message").value("must reference an active city"));
    }

    @Test
    void missingRequiredFieldBecomesA422ProblemDetail() throws Exception {
        mockMvc.perform(post("/api/v1/quotes").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "originCityId": 1, "loadSizeCode": "SMALL", "crewCode": "ONE",
                                  "accessCode": "ELEVATOR", "urgencyCode": "STANDARD" }"""))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.title").value("Validation failed"))
                .andExpect(jsonPath("$.errors[0].field").value("destinationCityId"));
    }

    private static Quote intercityQuote() {
        return new Quote(
                new City(1, "Белград", 44.7866, 20.4489, true),
                new City(2, "Нови-Сад", 45.2671, 19.8335, true),
                Optional.empty(), Optional.empty(), Optional.of(94L),
                small(), crewOne(), elevator(), standard(),
                List.of(new QuoteLine(QuoteLineType.ROUTE_BASE, rsd(479000)),
                        new QuoteLine(QuoteLineType.LOAD_SIZE, rsd(0)),
                        new QuoteLine(QuoteLineType.ROUNDING, rsd(1000))),
                rsd(480000));
    }

    private static Quote sameCityWithDistrictsQuote() {
        var belgrade = new City(1, "Белград", 44.7866, 20.4489, true);
        return new Quote(belgrade, belgrade,
                Optional.of(new District(1, 1, "Врачар", rsd(0))),
                Optional.of(new District(2, 1, "Гроцка", rsd(110000))),
                Optional.empty(),
                small(), crewOne(), elevator(), standard(),
                List.of(new QuoteLine(QuoteLineType.ROUTE_BASE, rsd(390000)),
                        new QuoteLine(QuoteLineType.DISTRICT, rsd(110000)),
                        new QuoteLine(QuoteLineType.LOAD_SIZE, rsd(0))),
                rsd(500000));
    }

    private static LoadSizeOption small() {
        return new LoadSizeOption(1, "SMALL", "Небольшая посылка", Optional.of("до 10 кг"), rsd(0));
    }

    private static CrewOption crewOne() {
        return new CrewOption(1, "ONE", "Водитель-грузчик", rsd(0));
    }

    private static AccessOption elevator() {
        return new AccessOption(1, "ELEVATOR", "Лифт есть", rsd(0));
    }

    private static UrgencyOption standard() {
        return new UrgencyOption(1, "STANDARD", "Обычная", Optional.empty(), Optional.empty());
    }

    private static Money rsd(long amountMinor) {
        return new Money(amountMinor, "RSD");
    }
}
