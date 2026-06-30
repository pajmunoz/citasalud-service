package org.ups.citasalud.infrastructure.persistence;

import org.springframework.stereotype.Repository;
import org.ups.citasalud.domain.model.Patient;
import org.ups.citasalud.domain.port.PatientRepository;
import org.ups.citasalud.infrastructure.persistence.mapper.PatientMapper;
import org.ups.citasalud.infrastructure.persistence.repository.PatientJpaRepository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class PatientRepositoryAdapter implements PatientRepository {

    private final PatientJpaRepository jpaRepository;

    public PatientRepositoryAdapter(PatientJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<Patient> findByEmail(String email) {
        return jpaRepository.findByEmail(email).map(PatientMapper::toDomain);
    }

    @Override
    public Optional<Patient> findById(UUID patientId) {
        return jpaRepository.findById(patientId).map(PatientMapper::toDomain);
    }
}
