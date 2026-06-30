package org.ups.citasalud.domain.usecase;

import org.ups.citasalud.domain.model.TimeSlot;
import org.ups.citasalud.domain.port.DoctorRepository;
import org.ups.citasalud.domain.port.TimeSlotRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

public class ListAvailableSlotsUseCase {

    private final DoctorRepository doctorRepository;
    private final TimeSlotRepository timeSlotRepository;

    public ListAvailableSlotsUseCase(DoctorRepository doctorRepository,
                                     TimeSlotRepository timeSlotRepository) {
        this.doctorRepository = doctorRepository;
        this.timeSlotRepository = timeSlotRepository;
    }

    public List<TimeSlot> execute(UUID doctorId, LocalDate date) {
        doctorRepository.findById(doctorId)
                .orElseThrow(() -> new NoSuchElementException("Doctor not found: " + doctorId));

        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Cannot query slots for a past date");
        }

        return timeSlotRepository.findAvailableByDoctorAndDate(doctorId, date);
    }
}
