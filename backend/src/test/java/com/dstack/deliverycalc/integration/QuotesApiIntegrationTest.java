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
 * Full-stack quote calculations against the real seed data: in-city work at
 * 2 000 RSD/hour with a 2-hour minimum, Belgrade↔Novi Sad at a flat 5 500 RSD,
 * same-day +500 RSD, rounding to 50 RSD, floor at 4 000 RSD.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
@DirtiesContext
class QuotesApiIntegrationTest {

    @LocalServerPort
    private int port;

    @Test
    void inCityMinimumJobCostsTwoHours() {
        postQuote(sameCity(1, 2))
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.originCity").isEqualTo("Белград")
                .jsonPath("$.destinationCity").isEqualTo("Белград")
                .jsonPath("$.estimatedHours").isEqualTo(2)
                .jsonPath("$.distanceKm").isEmpty()
                .jsonPath("$.currency").isEqualTo("RSD")
                .jsonPath("$.breakdown[0].label").isEqualTo("Работа курьера")
                .jsonPath("$.breakdown[0].amountMinor").isEqualTo(400000)
                .jsonPath("$.totalAmountMinor").isEqualTo(400000);
    }

    @Test
    void inCityScalesWithHours() {
        postQuote(sameCity(1, 5))
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.estimatedHours").isEqualTo(5)
                .jsonPath("$.totalAmountMinor").isEqualTo(1000000);
    }

    @Test
    void bothCitiesAreBilledHourlyWithinThemselves() {
        postQuote(sameCity(2, 3))
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.originCity").isEqualTo("Нови-Сад")
                .jsonPath("$.totalAmountMinor").isEqualTo(600000);
    }

    @Test
    void intercityUsesTheSeededFlatTariffInBothDirections() {
        postQuote(intercity(1, 2))
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.distanceKm").isEqualTo(94)
                .jsonPath("$.estimatedHours").isEmpty()
                .jsonPath("$.breakdown[0].label").isEqualTo("Межгородская подача")
                .jsonPath("$.totalAmountMinor").isEqualTo(550000);

        postQuote(intercity(2, 1))
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.totalAmountMinor").isEqualTo(550000);
    }

    @Test
    void sameDayAddsItsFlatSurcharge() {
        Map<String, Object> request = intercity(1, 2);
        request.put("urgencyCode", "SAME_DAY");

        postQuote(request)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.breakdown[1].label").isEqualTo("Срочность")
                .jsonPath("$.breakdown[1].amountMinor").isEqualTo(50000)
                .jsonPath("$.totalAmountMinor").isEqualTo(600000);
    }

    @Test
    void hoursBelowTheMinimumAreRejectedWith422() {
        postQuote(sameCity(1, 1))
                .expectStatus().isEqualTo(422)
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("estimatedHours")
                .jsonPath("$.errors[0].message").isEqualTo("must be at least 2");
    }

    @Test
    void missingHoursOnAnInCityJobAreRejectedWith422() {
        Map<String, Object> request = sameCity(1, 2);
        request.remove("estimatedHours");

        postQuote(request)
                .expectStatus().isEqualTo(422)
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("estimatedHours");
    }

    @Test
    void anUnservedRouteIsRejectedWith422() {
        // Niš is seeded but inactive, so it fails at the city check first;
        // an active pair without a tariff is unreachable by design today.
        postQuote(intercity(1, 3))
                .expectStatus().isEqualTo(422)
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("destinationCityId")
                .jsonPath("$.errors[0].message").isEqualTo("must reference an active city");
    }

    @Test
    void unknownUrgencyCodeIsRejectedWith422() {
        Map<String, Object> request = sameCity(1, 2);
        request.put("urgencyCode", "YESTERDAY");

        postQuote(request)
                .expectStatus().isEqualTo(422)
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("urgencyCode");
    }

    @Test
    void missingRequiredFieldIsRejectedWith422() {
        Map<String, Object> request = sameCity(1, 2);
        request.remove("destinationCityId");

        postQuote(request)
                .expectStatus().isEqualTo(422)
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("destinationCityId");
    }

    private RestTestClient.ResponseSpec postQuote(Map<String, Object> request) {
        return RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build()
                .post().uri("/api/v1/quotes")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange();
    }

    private static Map<String, Object> sameCity(long cityId, int hours) {
        Map<String, Object> request = new HashMap<>();
        request.put("originCityId", cityId);
        request.put("destinationCityId", cityId);
        request.put("estimatedHours", hours);
        request.put("urgencyCode", "STANDARD");
        return request;
    }

    private static Map<String, Object> intercity(long origin, long destination) {
        Map<String, Object> request = new HashMap<>();
        request.put("originCityId", origin);
        request.put("destinationCityId", destination);
        request.put("urgencyCode", "STANDARD");
        return request;
    }
}
