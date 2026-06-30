package org.ups.citasalud.infrastructure.persistence.mapper;

import org.ups.citasalud.domain.model.Patient;
import org.ups.citasalud.infrastructure.persistence.entity.PatientEntity;

public class PatientMapper {

    public static Patient toDomain(PatientEntity entity) {
        return new Patient(
                entity.getId(),
                entity.getFullName(),
                entity.getEmail(),
                entity.getPasswordHash(),
                entity.getPhoneNumber(),
                entity.getCreatedAt(),
                entity.isActive()
        );
    }

    public static PatientEntity toEntity(Patient domain) {
        return new PatientEntity(
                domain.getId(),
                domain.getFullName(),
                domain.getEmail(),
                domain.getPasswordHash(),
                domain.getPhoneNumber(),
                domain.getCreatedAt(),
                domain.isActive()
        );
    }
}
