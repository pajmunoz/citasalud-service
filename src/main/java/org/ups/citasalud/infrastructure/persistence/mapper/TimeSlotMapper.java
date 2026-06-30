package org.ups.citasalud.infrastructure.persistence.mapper;

import org.ups.citasalud.domain.model.TimeSlot;
import org.ups.citasalud.infrastructure.persistence.entity.TimeSlotEntity;

public class TimeSlotMapper {

    public static TimeSlot toDomain(TimeSlotEntity entity) {
        return new TimeSlot(
                entity.getId(),
                entity.getDoctorId(),
                entity.getStartDateTime(),
                entity.getEndDateTime(),
                entity.getStatus(),
                entity.getVersion()
        );
    }

    public static TimeSlotEntity toEntity(TimeSlot domain) {
        return new TimeSlotEntity(
                domain.getId(),
                domain.getDoctorId(),
                domain.getStartDateTime(),
                domain.getEndDateTime(),
                domain.getStatus(),
                domain.getVersion()
        );
    }
}
