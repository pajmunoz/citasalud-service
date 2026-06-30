package org.ups.citasalud.infrastructure.persistence.mapper;

import org.ups.citasalud.domain.model.Appointment;
import org.ups.citasalud.infrastructure.persistence.entity.AppointmentEntity;

public class AppointmentMapper {

    public static Appointment toDomain(AppointmentEntity entity) {
        return new Appointment(
                entity.getId(),
                entity.getPatientId(),
                entity.getDoctorId(),
                entity.getTimeSlotId(),
                entity.getStatus(),
                entity.getNotificationStatus(),
                entity.getCreatedAt(),
                entity.getConfirmedAt()
        );
    }

    public static AppointmentEntity toEntity(Appointment domain) {
        return new AppointmentEntity(
                domain.getId(),
                domain.getPatientId(),
                domain.getDoctorId(),
                domain.getTimeSlotId(),
                domain.getStatus(),
                domain.getNotificationStatus(),
                domain.getCreatedAt(),
                domain.getConfirmedAt()
        );
    }
}
