package org.ups.citasalud.functional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DisplayName("System Availability Functional Test (FR-009 — 24/7 health probe)")
class SystemAvailabilityFunctionalTest {

    @LocalServerPort
    private int port;

    private final TestRestTemplate restTemplate = new TestRestTemplate();

    @Test
    @DisplayName("Given the running service When the health probe is queried without auth Then it responds 200 UP (FR-009)")
    void givenRunningService_whenHealthProbeQueried_thenReturnsUpWithoutAuth() {
        // Given a running service exposing a liveness/readiness probe for 24/7 orchestration
        String healthUrl = "http://localhost:" + port + "/actuator/health";

        // When the probe is queried with no authentication
        ResponseEntity<Map> response = restTemplate.getForEntity(healthUrl, Map.class);

        // Then it is reachable and reports the application is UP
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().get("status")).isEqualTo("UP");
    }
}
