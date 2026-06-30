package org.ups.citasalud.infrastructure.persistence.mapper;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.ups.citasalud.domain.model.Doctor;
import org.ups.citasalud.domain.model.Patient;
import org.ups.citasalud.infrastructure.persistence.entity.DoctorEntity;
import org.ups.citasalud.infrastructure.persistence.entity.PatientEntity;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Persistence Mappers")
class MapperTest {

    @Test
    @DisplayName("PatientMapper.toDomain maps all fields from entity")
    void patientMapper_toDomain() {
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        PatientEntity entity = new PatientEntity(id, "Ana García", "ana@test.co",
                "bcrypt_hash", "+573001112233", now, true);

        Patient domain = PatientMapper.toDomain(entity);

        assertThat(domain.getId()).isEqualTo(id);
        assertThat(domain.getFullName()).isEqualTo("Ana García");
        assertThat(domain.getEmail()).isEqualTo("ana@test.co");
        assertThat(domain.getPasswordHash()).isEqualTo("bcrypt_hash");
        assertThat(domain.getPhoneNumber()).isEqualTo("+573001112233");
        assertThat(domain.getCreatedAt()).isEqualTo(now);
        assertThat(domain.isActive()).isTrue();
    }

    @Test
    @DisplayName("PatientMapper.toEntity maps all fields from domain")
    void patientMapper_toEntity() {
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        Patient domain = new Patient(id, "Carlos López", "carlos@test.co",
                "bcrypt_hash2", "+573009998877", now, false);

        PatientEntity entity = PatientMapper.toEntity(domain);

        assertThat(entity.getId()).isEqualTo(id);
        assertThat(entity.getFullName()).isEqualTo("Carlos López");
        assertThat(entity.getEmail()).isEqualTo("carlos@test.co");
        assertThat(entity.getPasswordHash()).isEqualTo("bcrypt_hash2");
        assertThat(entity.getPhoneNumber()).isEqualTo("+573009998877");
        assertThat(entity.getCreatedAt()).isEqualTo(now);
        assertThat(entity.isActive()).isFalse();
    }

    @Test
    @DisplayName("DoctorMapper.toDomain maps all fields from entity")
    void doctorMapper_toDomain() {
        UUID id = UUID.randomUUID();
        DoctorEntity entity = new DoctorEntity(id, "Dr. Pérez", "Neurología", "Piso 3", true);

        Doctor domain = DoctorMapper.toDomain(entity);

        assertThat(domain.getId()).isEqualTo(id);
        assertThat(domain.getFullName()).isEqualTo("Dr. Pérez");
        assertThat(domain.getSpecialty()).isEqualTo("Neurología");
        assertThat(domain.getLocation()).isEqualTo("Piso 3");
        assertThat(domain.isActive()).isTrue();
    }

    @Test
    @DisplayName("DoctorMapper.toEntity maps all fields from domain")
    void doctorMapper_toEntity() {
        UUID id = UUID.randomUUID();
        Doctor domain = new Doctor(id, "Dra. Torres", "Dermatología", "Consultorio 5", false);

        DoctorEntity entity = DoctorMapper.toEntity(domain);

        assertThat(entity.getId()).isEqualTo(id);
        assertThat(entity.getFullName()).isEqualTo("Dra. Torres");
        assertThat(entity.getSpecialty()).isEqualTo("Dermatología");
        assertThat(entity.getLocation()).isEqualTo("Consultorio 5");
        assertThat(entity.isActive()).isFalse();
    }
}
