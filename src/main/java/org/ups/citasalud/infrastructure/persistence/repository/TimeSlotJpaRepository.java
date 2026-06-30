package org.ups.citasalud.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.ups.citasalud.domain.model.SlotStatus;
import org.ups.citasalud.infrastructure.persistence.entity.TimeSlotEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface TimeSlotJpaRepository extends JpaRepository<TimeSlotEntity, UUID> {

    boolean existsByDoctorIdAndStartDateTime(UUID doctorId, LocalDateTime startDateTime);

    @Query("SELECT s FROM TimeSlotEntity s WHERE s.doctorId = :doctorId " +
           "AND s.status = :status " +
           "AND s.startDateTime >= :dayStart " +
           "AND s.startDateTime < :dayEnd " +
           "ORDER BY s.startDateTime")
    List<TimeSlotEntity> findByDoctorIdAndStatusAndStartDateTimeBetween(
            @Param("doctorId") UUID doctorId,
            @Param("status") SlotStatus status,
            @Param("dayStart") LocalDateTime dayStart,
            @Param("dayEnd") LocalDateTime dayEnd);
}
