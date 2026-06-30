package org.ups.citasalud.infrastructure.web.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.ups.citasalud.domain.model.Doctor;
import org.ups.citasalud.domain.model.TimeSlot;
import org.ups.citasalud.domain.usecase.ListAvailableDoctorsUseCase;
import org.ups.citasalud.domain.usecase.ListAvailableSlotsUseCase;
import org.ups.citasalud.infrastructure.web.dto.DoctorResponse;
import org.ups.citasalud.infrastructure.web.dto.TimeSlotResponse;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/doctors")
public class DoctorController {

    private final ListAvailableDoctorsUseCase listDoctorsUseCase;
    private final ListAvailableSlotsUseCase listSlotsUseCase;

    public DoctorController(ListAvailableDoctorsUseCase listDoctorsUseCase,
                            ListAvailableSlotsUseCase listSlotsUseCase) {
        this.listDoctorsUseCase = listDoctorsUseCase;
        this.listSlotsUseCase = listSlotsUseCase;
    }

    @GetMapping
    public ResponseEntity<List<DoctorResponse>> listDoctors() {
        List<DoctorResponse> response = listDoctorsUseCase.execute().stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{doctorId}/slots")
    public ResponseEntity<List<TimeSlotResponse>> listAvailableSlots(
            @PathVariable UUID doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {

        List<TimeSlotResponse> response = listSlotsUseCase.execute(doctorId, date).stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(response);
    }

    private DoctorResponse toDto(Doctor d) {
        return new DoctorResponse(d.getId(), d.getFullName(), d.getSpecialty(), d.getLocation());
    }

    private TimeSlotResponse toDto(TimeSlot s) {
        return new TimeSlotResponse(s.getId(), s.getStartDateTime(),
                s.getEndDateTime(), s.getStatus().name());
    }
}
