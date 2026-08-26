package com.dstack.deliverycalc.integration;

import com.dstack.deliverycalc.TestcontainersConfiguration;
import com.dstack.deliverycalc.adapter.persistence.JpaCityDistrictRepository;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.client.RestTestClient;

/**
 * Full-stack quote calculations against the real seed data (V3 + V4):
 * Belgrade flat 3 900 RSD, generic formula 1 500 + 35/km with road factor
 * 1.3, load categories +0/+300/+800/+1 500, districts +0…+1 100, extra
 * loader +1 000, stairs +500, SAME_DAY ×1.5, rounding 50 RSD, minimum
 * order 3 900 RSD.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
@DirtiesContext
class QuotesApiIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private JpaCityDistrictRepository districts;

    @Test
    void belgradeSameCitySmallStandardCostsTheFlatBase() {
        postQuote(request(1, 1))
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.originCity").isEqualTo("Белград")
                .jsonPath("$.destinationCity").isEqualTo("Белград")
                .jsonPath("$.distanceKm").isEmpty()
                .jsonPath("$.originDistrict").isEmpty()
                .jsonPath("$.currency").isEqualTo("RSD")
                .jsonPath("$.breakdown[0].label").isEqualTo("База (маршрут)")
                .jsonPath("$.breakdown[0].amountMinor").isEqualTo(390000)
                .jsonPath("$.totalAmountMinor").isEqualTo(390000);
    }

    @Test
    void intercityQuoteFollowsTheKilometres() {
        // Belgrade → Novi Sad: 72.1 km × 1.3 → 94 km; 1 500 + 94×35 = 4 790 → 4 800
        postQuote(request(1, 2))
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.distanceKm").isEqualTo(94)
                .jsonPath("$.breakdown[0].amountMinor").isEqualTo(479000)
                .jsonPath("$.totalAmountMinor").isEqualTo(480000);
    }

    @Test
    void farDistrictAddsItsSurchargeAndTheNearestOneDoesNot() {
        Map<String, Object> nearOnly = request(1, 1);
        nearOnly.put("originDistrictId", districtId("Врачар"));
        postQuote(nearOnly)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.originDistrict").isEqualTo("Врачар")
                .jsonPath("$.totalAmountMinor").isEqualTo(390000);

        Map<String, Object> withFar = request(1, 1);
        withFar.put("originDistrictId", districtId("Врачар"));
        withFar.put("destinationDistrictId", districtId("Гроцка"));
        postQuote(withFar)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.destinationDistrict").isEqualTo("Гроцка")
                .jsonPath("$.breakdown[1].label").isEqualTo("Надбавка за район")
                .jsonPath("$.breakdown[1].amountMinor").isEqualTo(110000)
                .jsonPath("$.totalAmountMinor").isEqualTo(500000);
    }

    @Test
    void loadCrewAndAccessSurchargesStackOnTheFlatBase() {
        Map<String, Object> request = request(1, 1);
        request.put("loadSizeCode", "LARGE");
        request.put("crewCode", "TWO");
        request.put("accessCode", "STAIRS");

        // 3 900 + 800 + 1 000 + 500 = 6 200 RSD
        postQuote(request)
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.breakdown[1].label").isEqualTo("За объём груза")
                .jsonPath("$.breakdown[1].amountMinor").isEqualTo(80000)
                .jsonPath("$.breakdown[2].label").isEqualTo("Дополнительный грузчик")
                .jsonPath("$.breakdown[2].amountMinor").isEqualTo(100000)
                .jsonPath("$.breakdown[3].label").isEqualTo("Подъём без лифта")
                .jsonPath("$.breakdown[3].amountMinor").isEqualTo(50000)
                .jsonPath("$.totalAmountMinor").isEqualTo(620000);
    }

    @Test
    void lowFareIsClampedToTheMinimumOrder() {
        // Novi Sad same-city has no tariff row: generic base 1 500 RSD → 3 900
        postQuote(request(2, 2))
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.breakdown[0].amountMinor").isEqualTo(150000)
                .jsonPath("$.breakdown[2].label").isEqualTo("Минимальная стоимость заказа")
                .jsonPath("$.breakdown[2].amountMinor").isEqualTo(240000)
                .jsonPath("$.totalAmountMinor").isEqualTo(390000);
    }

    @Test
    void inactiveCityIsRejectedWith422() {
        postQuote(request(1, 3))
                .expectStatus().isEqualTo(422)
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.title").isEqualTo("Validation failed")
                .jsonPath("$.errors[0].field").isEqualTo("destinationCityId")
                .jsonPath("$.errors[0].message").isEqualTo("must reference an active city");
    }

    @Test
    void districtOfAnotherCityIsRejectedWith422() {
        Map<String, Object> request = request(2, 2);
        request.put("originDistrictId", districtId("Врачар"));

        postQuote(request)
                .expectStatus().isEqualTo(422)
                .expectBody()
                .jsonPath("$.errors[0].field").isEqualTo("originDistrictId");
    }

    @Test
    void unknownOptionCodesAreRejectedWith422() {
        Map<String, Object> badLoad = request(1, 2);
        badLoad.put("loadSizeCode", "GIGANTIC");
        postQuote(badLoad).expectStatus().isEqualTo(422)
                .expectBody().jsonPath("$.errors[0].field").isEqualTo("loadSizeCode");

        Map<String, Object> badCrew = request(1, 2);
        badCrew.put("crewCode", "THREE");
        postQuote(badCrew).expectStatus().isEqualTo(422)
                .expectBody().jsonPath("$.errors[0].field").isEqualTo("crewCode");

        Map<String, Object> badAccess = request(1, 2);
        badAccess.put("accessCode", "ROPE");
        postQuote(badAccess).expectStatus().isEqualTo(422)
                .expectBody().jsonPath("$.errors[0].field").isEqualTo("accessCode");

        Map<String, Object> badUrgency = request(1, 2);
        badUrgency.put("urgencyCode", "YESTERDAY");
        postQuote(badUrgency).expectStatus().isEqualTo(422)
                .expectBody().jsonPath("$.errors[0].field").isEqualTo("urgencyCode");
    }

    @Test
    void missingRequiredFieldIsRejectedWith422() {
        Map<String, Object> withoutDestination = request(1, 2);
        withoutDestination.remove("destinationCityId");

        postQuote(withoutDestination)
                .expectStatus().isEqualTo(422)
                .expectHeader().contentType(MediaType.APPLICATION_PROBLEM_JSON)
                .expectBody()
                .jsonPath("$.title").isEqualTo("Validation failed")
                .jsonPath("$.errors[0].field").isEqualTo("destinationCityId");
    }

    /** District ids are assigned by the migration, so look them up by name. */
    private long districtId(String name) {
        return districts.findAll().stream()
                .filter(d -> d.getName().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("district not seeded: " + name))
                .getId();
    }

    private RestTestClient.ResponseSpec postQuote(Map<String, Object> request) {
        return client()
                .post().uri("/api/v1/quotes")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .exchange();
    }

    private RestTestClient client() {
        return RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }

    private static Map<String, Object> request(long origin, long destination) {
        Map<String, Object> request = new HashMap<>();
        request.put("originCityId", origin);
        request.put("destinationCityId", destination);
        request.put("loadSizeCode", "SMALL");
        request.put("crewCode", "ONE");
        request.put("accessCode", "ELEVATOR");
        request.put("urgencyCode", "STANDARD");
        return request;
    }
}
