package org.ups.citasalud.domain.port;

import org.ups.citasalud.domain.model.TimeSlot;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TimeSlotRepository {

    List<TimeSlot> findAvailableByDoctorAndDate(UUID doctorId, LocalDate date);

    Optional<TimeSlot> findById(UUID slotId);

    TimeSlot save(TimeSlot slot);
}
