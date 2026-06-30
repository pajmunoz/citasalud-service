package org.ups.citasalud.infrastructure.persistence;

import org.springframework.stereotype.Repository;
import org.ups.citasalud.domain.model.Doctor;
import org.ups.citasalud.domain.port.DoctorRepository;
import org.ups.citasalud.infrastructure.persistence.mapper.DoctorMapper;
import org.ups.citasalud.infrastructure.persistence.repository.DoctorJpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class DoctorRepositoryAdapter implements DoctorRepository {

    private final DoctorJpaRepository jpaRepository;

    public DoctorRepositoryAdapter(DoctorJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<Doctor> findAllActive() {
        return jpaRepository.findByActiveTrue().stream()
                .map(DoctorMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Doctor> findById(UUID doctorId) {
        return jpaRepository.findById(doctorId).map(DoctorMapper::toDomain);
    }
}
