package com.dstack.deliverycalc.integration;

import com.dstack.deliverycalc.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
@DirtiesContext
class PricingOptionsApiIntegrationTest {

    @LocalServerPort
    private int port;

    @Test
    void reportsTheSeededHourlyTermsAndUrgencyChoices() {
        RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build()
                .get().uri("/api/v1/pricing-options")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.ratePerHourMinor").isEqualTo(200000)
                .jsonPath("$.minimumHours").isEqualTo(2)
                .jsonPath("$.currency").isEqualTo("RSD")
                .jsonPath("$.urgencyOptions.length()").isEqualTo(2)
                .jsonPath("$.urgencyOptions[0].code").isEqualTo("STANDARD")
                .jsonPath("$.urgencyOptions[1].code").isEqualTo("SAME_DAY");
    }
}
