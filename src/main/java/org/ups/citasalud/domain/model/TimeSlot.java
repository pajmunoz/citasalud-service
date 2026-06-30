package org.ups.citasalud.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class TimeSlot {

    private UUID id;
    private UUID doctorId;
    private LocalDateTime startDateTime;
    private LocalDateTime endDateTime;
    private SlotStatus status;
    private Long version;

    public TimeSlot() {}

    public TimeSlot(UUID id, UUID doctorId, LocalDateTime startDateTime,
                    LocalDateTime endDateTime, SlotStatus status, Long version) {
        this.id = id;
        this.doctorId = doctorId;
        this.startDateTime = startDateTime;
        this.endDateTime = endDateTime;
        this.status = status;
        this.version = version;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public UUID getDoctorId() { return doctorId; }
    public void setDoctorId(UUID doctorId) { this.doctorId = doctorId; }

    public LocalDateTime getStartDateTime() { return startDateTime; }
    public void setStartDateTime(LocalDateTime startDateTime) { this.startDateTime = startDateTime; }

    public LocalDateTime getEndDateTime() { return endDateTime; }
    public void setEndDateTime(LocalDateTime endDateTime) { this.endDateTime = endDateTime; }

    public SlotStatus getStatus() { return status; }
    public void setStatus(SlotStatus status) { this.status = status; }

    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}
