package org.ups.citasalud.infrastructure.persistence;

import jakarta.persistence.OptimisticLockException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Repository;
import org.ups.citasalud.domain.model.SlotNotAvailableException;
import org.ups.citasalud.domain.model.SlotStatus;
import org.ups.citasalud.domain.model.TimeSlot;
import org.ups.citasalud.domain.port.TimeSlotRepository;
import org.ups.citasalud.infrastructure.persistence.mapper.TimeSlotMapper;
import org.ups.citasalud.infrastructure.persistence.repository.TimeSlotJpaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TimeSlotRepositoryAdapter implements TimeSlotRepository {

    private final TimeSlotJpaRepository jpaRepository;

    public TimeSlotRepositoryAdapter(TimeSlotJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<TimeSlot> findAvailableByDoctorAndDate(UUID doctorId, LocalDate date) {
        LocalDateTime dayStart = date.atStartOfDay();
        LocalDateTime dayEnd = date.atTime(LocalTime.MAX);
        return jpaRepository.findByDoctorIdAndStatusAndStartDateTimeBetween(
                doctorId, SlotStatus.AVAILABLE, dayStart, dayEnd)
                .stream()
                .map(TimeSlotMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<TimeSlot> findById(UUID slotId) {
        return jpaRepository.findById(slotId).map(TimeSlotMapper::toDomain);
    }

    @Override
    public TimeSlot save(TimeSlot slot) {
        try {
            return TimeSlotMapper.toDomain(
                    jpaRepository.save(TimeSlotMapper.toEntity(slot)));
        } catch (OptimisticLockException | OptimisticLockingFailureException e) {
            throw new SlotNotAvailableException(
                    "El turno fue reservado por otro paciente. Por favor elige otro horario.");
        }
    }
}
