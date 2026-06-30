package org.ups.citasalud.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Appointment {

    private UUID id;
    private UUID patientId;
    private UUID doctorId;
    private UUID timeSlotId;
    private AppointmentStatus status;
    private NotificationStatus notificationStatus;
    private LocalDateTime createdAt;
    private LocalDateTime confirmedAt;

    public Appointment() {}

    public Appointment(UUID id, UUID patientId, UUID doctorId, UUID timeSlotId,
                       AppointmentStatus status, NotificationStatus notificationStatus,
                       LocalDateTime createdAt, LocalDateTime confirmedAt) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.timeSlotId = timeSlotId;
        this.status = status;
        this.notificationStatus = notificationStatus;
        this.createdAt = createdAt;
        this.confirmedAt = confirmedAt;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getPatientId() { return patientId; }
    public void setPatientId(UUID patientId) { this.patientId = patientId; }

    public UUID getDoctorId() { return doctorId; }
    public void setDoctorId(UUID doctorId) { this.doctorId = doctorId; }

    public UUID getTimeSlotId() { return timeSlotId; }
    public void setTimeSlotId(UUID timeSlotId) { this.timeSlotId = timeSlotId; }

    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }

    public NotificationStatus getNotificationStatus() { return notificationStatus; }
    public void setNotificationStatus(NotificationStatus notificationStatus) {
        this.notificationStatus = notificationStatus;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getConfirmedAt() { return confirmedAt; }
    public void setConfirmedAt(LocalDateTime confirmedAt) { this.confirmedAt = confirmedAt; }
}
