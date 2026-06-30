package org.ups.citasalud.functional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.ups.citasalud.domain.model.Doctor;
import org.ups.citasalud.domain.port.NotificationGateway;
import org.ups.citasalud.infrastructure.notification.FakeNotificationGateway;
import org.ups.citasalud.infrastructure.persistence.repository.DoctorJpaRepository;
import org.ups.citasalud.infrastructure.persistence.repository.TimeSlotJpaRepository;
import org.ups.citasalud.infrastructure.web.dto.AppointmentResponse;
import org.ups.citasalud.infrastructure.web.dto.BookAppointmentRequest;
import org.ups.citasalud.infrastructure.web.dto.DoctorResponse;
import org.ups.citasalud.infrastructure.web.dto.LoginRequest;
import org.ups.citasalud.infrastructure.web.dto.LoginResponse;
import org.ups.citasalud.infrastructure.web.dto.TimeSlotResponse;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DisplayName("BookAppointment Functional Test (US-01)")
class BookAppointmentFunctionalTest {

    @TestConfiguration
    static class FakeNotificationConfig {
        @Bean
        @Primary
        public NotificationGateway fakeNotificationGateway() {
            return new FakeNotificationGateway();
        }
    }

    @LocalServerPort
    private int port;

    private TestRestTemplate restTemplate = new TestRestTemplate();

    @Autowired
    private NotificationGateway notificationGateway;

    @Autowired
    private TimeSlotJpaRepository timeSlotJpaRepository;

    private String baseUrl;
    private String authToken;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api/v1";
        ((FakeNotificationGateway) notificationGateway).reset();
        authToken = login();
    }

    @Test
    @DisplayName("Given logged in patient When books available slot Then appointment confirmed and WhatsApp sent")
    void givenLoggedInPatient_whenBooksAvailableSlot_thenAppointmentConfirmedAndWhatsAppSent() {
        // Given
        String token = authToken;
        DoctorResponse[] doctors = listDoctors(token);
        assertThat(doctors).isNotEmpty();

        DoctorResponse doctor = doctors[0];
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        TimeSlotResponse[] slots = listSlots(token, doctor.id(), tomorrow);
        assertThat(slots).isNotEmpty();

        TimeSlotResponse slot = Arrays.stream(slots)
                .filter(s -> "AVAILABLE".equals(s.status()))
                .findFirst()
                .orElseThrow();

        // When
        HttpHeaders headers = bearerHeaders(token);
        BookAppointmentRequest request = new BookAppointmentRequest(slot.id());
        ResponseEntity<AppointmentResponse> response = restTemplate.exchange(
                baseUrl + "/appointments",
                HttpMethod.POST,
                new HttpEntity<>(request, headers),
                AppointmentResponse.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        AppointmentResponse appointment = response.getBody();
        assertThat(appointment).isNotNull();
        assertThat(appointment.status()).isEqualTo("CONFIRMED");
        assertThat(appointment.notificationStatus()).isIn("SENT", "FAILED");
        assertThat(((FakeNotificationGateway) notificationGateway).getSentNotifications())
                .hasSize(1);
    }

    @Test
    @DisplayName("Given occupied slot When patient tries to book Then 409 SLOT_NOT_AVAILABLE")
    void givenOccupiedSlot_whenPatientTriesToBook_then409() {
        // Given - book a slot first
        DoctorResponse[] doctors = listDoctors(authToken);
        DoctorResponse doctor = doctors[0];
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        TimeSlotResponse[] slots = listSlots(authToken, doctor.id(), tomorrow);
        TimeSlotResponse slot = Arrays.stream(slots)
                .filter(s -> "AVAILABLE".equals(s.status()))
                .findFirst().orElseThrow();

        // Book it
        HttpHeaders headers = bearerHeaders(authToken);
        restTemplate.exchange(baseUrl + "/appointments", HttpMethod.POST,
                new HttpEntity<>(new BookAppointmentRequest(slot.id()), headers),
                AppointmentResponse.class);

        // When - try to book same slot again
        ResponseEntity<Map> response = restTemplate.exchange(
                baseUrl + "/appointments", HttpMethod.POST,
                new HttpEntity<>(new BookAppointmentRequest(slot.id()), headers),
                Map.class);

        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).containsKey("code");
        assertThat(response.getBody().get("code")).isEqualTo("SLOT_NOT_AVAILABLE");
    }

    @Test
    @DisplayName("Given unauthenticated request When accessing protected endpoint Then 401")
    void givenUnauthenticated_whenAccessProtected_then401() {
        ResponseEntity<Map> response = restTemplate.getForEntity(
                baseUrl + "/doctors", Map.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    private String login() {
        ResponseEntity<LoginResponse> response = restTemplate.postForEntity(
                baseUrl + "/auth/login",
                new LoginRequest("paciente@citasalud.co", "Test1234!"),
                LoginResponse.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        return response.getBody().token();
    }

    private DoctorResponse[] listDoctors(String token) {
        HttpHeaders headers = bearerHeaders(token);
        ResponseEntity<DoctorResponse[]> response = restTemplate.exchange(
                baseUrl + "/doctors", HttpMethod.GET,
                new HttpEntity<>(headers), DoctorResponse[].class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return response.getBody();
    }

    private TimeSlotResponse[] listSlots(String token, java.util.UUID doctorId, LocalDate date) {
        HttpHeaders headers = bearerHeaders(token);
        ResponseEntity<TimeSlotResponse[]> response = restTemplate.exchange(
                baseUrl + "/doctors/" + doctorId + "/slots?date=" + date,
                HttpMethod.GET, new HttpEntity<>(headers), TimeSlotResponse[].class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return response.getBody();
    }

    private HttpHeaders bearerHeaders(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }
}
