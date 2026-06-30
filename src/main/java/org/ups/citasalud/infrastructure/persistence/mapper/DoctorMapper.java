package org.ups.citasalud.infrastructure.persistence.mapper;

import org.ups.citasalud.domain.model.Doctor;
import org.ups.citasalud.infrastructure.persistence.entity.DoctorEntity;

public class DoctorMapper {

    public static Doctor toDomain(DoctorEntity entity) {
        return new Doctor(
                entity.getId(),
                entity.getFullName(),
                entity.getSpecialty(),
                entity.getLocation(),
                entity.isActive()
        );
    }

    public static DoctorEntity toEntity(Doctor domain) {
        return new DoctorEntity(
                domain.getId(),
                domain.getFullName(),
                domain.getSpecialty(),
                domain.getLocation(),
                domain.isActive()
        );
    }
}
