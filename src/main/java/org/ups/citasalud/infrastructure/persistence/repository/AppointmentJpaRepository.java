package org.ups.citasalud.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.ups.citasalud.domain.model.AppointmentStatus;
import org.ups.citasalud.infrastructure.persistence.entity.AppointmentEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface AppointmentJpaRepository extends JpaRepository<AppointmentEntity, UUID> {

    @Query("SELECT a FROM AppointmentEntity a " +
           "JOIN TimeSlotEntity s ON s.id = a.timeSlotId " +
           "WHERE a.patientId = :patientId " +
           "AND a.status = :status " +
           "AND s.startDateTime > :now " +
           "ORDER BY s.startDateTime")
    List<AppointmentEntity> findFutureByPatientAndStatus(
            @Param("patientId") UUID patientId,
            @Param("status") AppointmentStatus status,
            @Param("now") LocalDateTime now);
}
