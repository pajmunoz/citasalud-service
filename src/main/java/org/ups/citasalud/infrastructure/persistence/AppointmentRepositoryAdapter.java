package org.ups.citasalud.infrastructure.persistence;

import org.springframework.stereotype.Repository;
import org.ups.citasalud.domain.model.Appointment;
import org.ups.citasalud.domain.model.AppointmentStatus;
import org.ups.citasalud.domain.port.AppointmentRepository;
import org.ups.citasalud.infrastructure.persistence.mapper.AppointmentMapper;
import org.ups.citasalud.infrastructure.persistence.repository.AppointmentJpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class AppointmentRepositoryAdapter implements AppointmentRepository {

    private final AppointmentJpaRepository jpaRepository;

    public AppointmentRepositoryAdapter(AppointmentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Appointment save(Appointment appointment) {
        return AppointmentMapper.toDomain(
                jpaRepository.save(AppointmentMapper.toEntity(appointment)));
    }

    @Override
    public List<Appointment> findFutureConfirmedByPatient(UUID patientId) {
        return jpaRepository.findFutureByPatientAndStatus(
                patientId, AppointmentStatus.CONFIRMED, LocalDateTime.now())
                .stream()
                .map(AppointmentMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Appointment> findById(UUID appointmentId) {
        return jpaRepository.findById(appointmentId).map(AppointmentMapper::toDomain);
    }
}
