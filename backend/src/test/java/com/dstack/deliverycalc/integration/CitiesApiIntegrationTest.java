package com.dstack.deliverycalc.integration;

import com.dstack.deliverycalc.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.client.RestTestClient;

/** Full-stack test: HTTP → controller → service → JPA → seeded Postgres. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
@DirtiesContext
class CitiesApiIntegrationTest {

    @LocalServerPort
    private int port;

    @Test
    void returnsOnlyActiveCitiesOrderedByName() {
        client().get().uri("/api/v1/cities")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(2)
                .jsonPath("$[0].name").isEqualTo("Белград")
                .jsonPath("$[0].latitude").isEqualTo(44.7866)
                .jsonPath("$[0].longitude").isEqualTo(20.4489)
                .jsonPath("$[1].name").isEqualTo("Нови-Сад")
                .jsonPath("$[0].active").doesNotExist();
    }

    @Test
    void belgradeCarriesItsDistrictsOrderedBySurcharge() {
        client().get().uri("/api/v1/cities")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].districts.length()").isEqualTo(13)
                .jsonPath("$[0].districts[0].surchargeAmountMinor").isEqualTo(0)
                .jsonPath("$[0].districts[12].name").isEqualTo("Гроцка")
                .jsonPath("$[0].districts[12].surchargeAmountMinor").isEqualTo(110000)
                // Novi Sad has no districts seeded yet
                .jsonPath("$[1].districts.length()").isEqualTo(0);
    }

    private RestTestClient client() {
        return RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }
}
