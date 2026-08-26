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
class ActuatorAndDocsIntegrationTest {

    @LocalServerPort
    private int port;

    @Test
    void healthReportsUpIncludingTheDatabaseCheck() {
        client().get().uri("/actuator/health")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("UP");
    }

    @Test
    void metricsEndpointExposesJvmAndHttpMetrics() {
        client().get().uri("/api/v1/cities").exchange().expectStatus().isOk();

        client().get().uri("/actuator/metrics")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.names[?(@ == 'jvm.memory.used')]").exists()
                .jsonPath("$.names[?(@ == 'http.server.requests')]").exists();
    }

    @Test
    void openApiSpecCoversBothEndpoints() {
        client().get().uri("/v3/api-docs")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.openapi").exists()
                .jsonPath("$.paths['/api/v1/cities']").exists()
                .jsonPath("$.paths['/api/v1/quotes']").exists();
    }

    private RestTestClient client() {
        return RestTestClient.bindToServer().baseUrl("http://localhost:" + port).build();
    }
}
