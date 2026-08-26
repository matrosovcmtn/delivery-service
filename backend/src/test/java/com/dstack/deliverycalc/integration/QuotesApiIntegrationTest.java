package com.dstack.deliverycalc.integration;

import com.dstack.deliverycalc.TestcontainersConfiguration;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * Full-stack quote calculations against the real seed data (see
 * V3__seed_pricing.sql): Belgrade flat 3 900 RSD, generic formula
 * 700 + 22/km with road factor 1.3, HEAVY +300, SAME_DAY ×1.5,
 * rounding to 50 RSD, minimum order 3 900 RSD.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
@DirtiesContext
class QuotesApiIntegrationTest {

    @LocalServerPort
    private int port;

    @Test
    void belgradeSameCityLightStandardCostsTheFlatBase() {
        postQuote(quoteRequest(1, 1, "LIGHT", "STANDARD"))
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.originCity").isEqualTo("Белград")
                .jsonPath("$.destinationCity").isEqualTo("Белград")
                .jsonPath("$.distanceKm").isEmpty()
                .jsonPath("$.currency").isEqualTo("RSD")
                .jsonPath("$.breakdown[0].label").isEqualTo("База (маршрут)")
                .jsonPath("$.breakdown[0].amountMinor").isEqualTo(390000)
                .jsonPath("$.breakdown[1].label").isEqualTo("За объём груза")
                .jsonPath("$.breakdown[1].amountMinor").isEqualTo(0)
                .jsonPath("$.totalAmountMinor").isEqualTo(390000);
    }

    @Test
    void intercityQuoteComputesDistanceUrgencyAndRounding() {
        // Belgrade → Novi Sad: 72.1 km × 1.3 → 94 km; (700 + 94×22 + 300) × 1.5
        // = 4 602 RSD → rounded down to 4 600
        postQuote(quoteRequest(1, 2, "HEAVY", "SAME_DAY"))
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.distanceKm").isEqualTo(94)
                .jsonPath("$.breakdown[0].amountMinor").isEqualTo(276800)
                .jsonPath("$.breakdown[1].amountMinor").isEqualTo(30000)
                .jsonPath("$.breakdown[2].label").isEqualTo("Срочность")
                .jsonPath("$.breakdown[2].amountMinor").isEqualTo(153400)
                .jsonPath("$.breakdown[3].label").isEqualTo("Округление")
                .jsonPath("$.breakdown[3].amountMinor").isEqualTo(-200)
                .jsonPath("$.totalAmountMinor").isEqualTo(460000);
    }

    @Test
    void lowIntercityFareIsClampedToTheMinimumOrder() {
        // Novi Sad same-city has no tariff row: generic base 700 RSD → 3 900
        postQuote(quoteRequest(2, 2, "LIGHT", "STANDARD"))
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.breakdown[0].amountMinor").isEqualTo(70000)
                .jsonPath("$.breakdown[2].label").isEqualTo("Минимальная стоимость заказа")
                .jsonPath("$.breakdown[2].amountMinor").isEqualTo(320000)
                .jsonPath("$.totalAmountMinor").isEqualTo(390000);
    }

    @Test
    void inactiveCityIsRejectedWith422() {
        postQuote(quoteRequest(1, 3, "LIGHT", "STANDARD"))
                .expectStatus().isEqualTo(422)
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.title").isEqualTo("Validation failed")
                .jsonPath("$.errors[0].field").isEqualTo("destinationCityId")
                .jsonPath("$.errors[0].message").isEqualTo("must reference an active city");
    }

    @Test
    void unknownLoadSizeCodeIsRejectedWith422() {
        postQuote(quoteRequest(1, 2, "GIGANTIC", "STANDARD"))
                .expectStatus().isEqualTo(422)
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("loadSizeCode");
    }

    @Test
    void unknownUrgencyCodeIsRejectedWith422() {
        postQuote(quoteRequest(1, 2, "LIGHT", "YESTERDAY"))
                .expectStatus().isEqualTo(422)
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("urgencyCode");
    }

    @Test
    void missingRequiredFieldIsRejectedWith422() {
        Map<String, Object> withoutDestination = new HashMap<>(quoteRequest(1, 2, "LIGHT", "STANDARD"));
        withoutDestination.remove("destinationCityId");

        postQuote(withoutDestination)
                .expectStatus().isEqualTo(422)
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.title").isEqualTo("Validation failed")
                .jsonPath("$.errors[0].field").isEqualTo("destinationCityId");
    }

    private RestTestClient.ResponseSpec postQuote(Map<String, Object> request) {
        return RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build()
                .post().uri("/api/v1/quotes")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange();
    }

    private static Map<String, Object> quoteRequest(long origin, long destination, String load, String urgency) {
        return Map.of(
                "originCityId", origin,
                "destinationCityId", destination,
                "loadSizeCode", load,
                "urgencyCode", urgency);
    }
}
