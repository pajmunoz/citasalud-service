package org.ups.citasalud.infrastructure.notification;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Answers;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;
import org.ups.citasalud.domain.model.Appointment;
import org.ups.citasalud.domain.model.AppointmentStatus;
import org.ups.citasalud.domain.model.Doctor;
import org.ups.citasalud.domain.model.NotificationStatus;
import org.ups.citasalud.domain.model.Patient;
import org.ups.citasalud.domain.model.SlotStatus;
import org.ups.citasalud.domain.model.TimeSlot;
import org.ups.citasalud.domain.port.NotificationResult;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("WhatsAppNotificationAdapter")
class WhatsAppNotificationAdapterTest {

    @Test
    @DisplayName("Given successful HTTP call When sendBookingConfirmation Then returns SENT")
    @SuppressWarnings("unchecked")
    void sendBookingConfirmation_success_returnsSent() {
        RestClient restClient = mock(RestClient.class, Answers.RETURNS_DEEP_STUBS);
        when(restClient.post()
                .uri(anyString(), (Object) any())
                .body(any())
                .retrieve()
                .toBodilessEntity())
                .thenReturn(ResponseEntity.ok(null));

        WhatsAppNotificationAdapter adapter = new WhatsAppNotificationAdapter(restClient, "test-phone-id");
        NotificationResult result = adapter.sendBookingConfirmation(
                buildAppointment(), buildPatient(), buildDoctor(), buildSlot());

        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    @DisplayName("Given HTTP exception When sendBookingConfirmation Then returns FAILED")
    void sendBookingConfirmation_httpError_returnsFailed() {
        RestClient restClient = mock(RestClient.class);
        when(restClient.post()).thenThrow(new RuntimeException("Connection refused"));

        WhatsAppNotificationAdapter adapter = new WhatsAppNotificationAdapter(restClient, "test-phone-id");
        NotificationResult result = adapter.sendBookingConfirmation(
                buildAppointment(), buildPatient(), buildDoctor(), buildSlot());

        assertThat(result.isSuccess()).isFalse();
    }

    private Appointment buildAppointment() {
        return new Appointment(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                UUID.randomUUID(), AppointmentStatus.CONFIRMED, NotificationStatus.PENDING,
                LocalDateTime.now(), LocalDateTime.now());
    }

    private Patient buildPatient() {
        return new Patient(UUID.randomUUID(), "Paciente Test", "test@test.co",
                "hash", "+573001234567", LocalDateTime.now(), true);
    }

    private Doctor buildDoctor() {
        return new Doctor(UUID.randomUUID(), "Dr. Test", "General", "Consultorio 1", true);
    }

    private TimeSlot buildSlot() {
        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(8).withMinute(0);
        return new TimeSlot(UUID.randomUUID(), UUID.randomUUID(), start,
                start.plusMinutes(30), SlotStatus.OCCUPIED, 1L);
    }
}
