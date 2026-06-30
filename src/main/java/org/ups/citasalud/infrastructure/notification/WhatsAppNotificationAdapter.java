package org.ups.citasalud.infrastructure.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.ups.citasalud.domain.model.Appointment;
import org.ups.citasalud.domain.model.Doctor;
import org.ups.citasalud.domain.model.Patient;
import org.ups.citasalud.domain.model.TimeSlot;
import org.ups.citasalud.domain.port.NotificationGateway;
import org.ups.citasalud.domain.port.NotificationResult;

import java.time.format.DateTimeFormatter;
import java.util.Map;

@Component
public class WhatsAppNotificationAdapter implements NotificationGateway {

    private static final Logger log = LoggerFactory.getLogger(WhatsAppNotificationAdapter.class);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final RestClient restClient;
    private final String fromPhoneId;

    @Autowired
    public WhatsAppNotificationAdapter(
            @Value("${app.whatsapp.api-url}") String apiUrl,
            @Value("${app.whatsapp.token}") String token,
            @Value("${app.whatsapp.from-phone-id}") String fromPhoneId) {
        this.fromPhoneId = fromPhoneId;
        this.restClient = RestClient.builder()
                .baseUrl(apiUrl)
                .defaultHeader("Authorization", "Bearer " + token)
                .build();
    }

    WhatsAppNotificationAdapter(RestClient restClient, String fromPhoneId) {
        this.restClient = restClient;
        this.fromPhoneId = fromPhoneId;
    }

    @Override
    public NotificationResult sendBookingConfirmation(Appointment appointment, Patient patient,
                                                      Doctor doctor, TimeSlot slot) {
        try {
            String message = buildMessage(doctor, slot);
            Map<String, Object> body = Map.of(
                    "messaging_product", "whatsapp",
                    "to", patient.getPhoneNumber(),
                    "type", "text",
                    "text", Map.of("body", message)
            );

            restClient.post()
                    .uri("/{phoneId}/messages", fromPhoneId)
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();

            log.info("WhatsApp notification sent to {} for appointment {}",
                    patient.getPhoneNumber(), appointment.getId());
            return NotificationResult.sent();

        } catch (Exception e) {
            log.warn("WhatsApp notification failed for appointment {}: {}",
                    appointment.getId(), e.getMessage());
            return NotificationResult.failed(e.getMessage());
        }
    }

    private String buildMessage(Doctor doctor, TimeSlot slot) {
        return String.format(
                "✅ Cita confirmada%n" +
                "Médico: %s%n" +
                "Fecha: %s%n" +
                "Hora: %s%n" +
                "Lugar: %s",
                doctor.getFullName(),
                slot.getStartDateTime().format(DATE_FMT),
                slot.getStartDateTime().format(TIME_FMT),
                doctor.getLocation()
        );
    }
}
