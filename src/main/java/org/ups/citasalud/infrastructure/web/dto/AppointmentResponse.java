package org.ups.citasalud.infrastructure.web.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record AppointmentResponse(
        UUID id,
        UUID patientId,
        DoctorResponse doctor,
        TimeSlotResponse timeSlot,
        String status,
        String notificationStatus,
        LocalDateTime confirmedAt
) {}
