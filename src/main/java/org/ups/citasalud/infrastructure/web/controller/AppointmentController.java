package org.ups.citasalud.infrastructure.web.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.ups.citasalud.domain.model.Appointment;
import org.ups.citasalud.domain.model.Doctor;
import org.ups.citasalud.domain.model.TimeSlot;
import org.ups.citasalud.domain.port.DoctorRepository;
import org.ups.citasalud.domain.port.PatientRepository;
import org.ups.citasalud.domain.port.TimeSlotRepository;
import org.ups.citasalud.domain.usecase.BookAppointmentUseCase;
import org.ups.citasalud.domain.usecase.GetAppointmentUseCase;
import org.ups.citasalud.infrastructure.web.dto.AppointmentResponse;
import org.ups.citasalud.infrastructure.web.dto.BookAppointmentRequest;
import org.ups.citasalud.infrastructure.web.dto.DoctorResponse;
import org.ups.citasalud.infrastructure.web.dto.TimeSlotResponse;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class AppointmentController {

    private final BookAppointmentUseCase bookAppointmentUseCase;
    private final GetAppointmentUseCase getAppointmentUseCase;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final TimeSlotRepository timeSlotRepository;

    public AppointmentController(BookAppointmentUseCase bookAppointmentUseCase,
                                  GetAppointmentUseCase getAppointmentUseCase,
                                  PatientRepository patientRepository,
                                  DoctorRepository doctorRepository,
                                  TimeSlotRepository timeSlotRepository) {
        this.bookAppointmentUseCase = bookAppointmentUseCase;
        this.getAppointmentUseCase = getAppointmentUseCase;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.timeSlotRepository = timeSlotRepository;
    }

    @PostMapping("/appointments")
    public ResponseEntity<AppointmentResponse> bookAppointment(
            @Valid @RequestBody BookAppointmentRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {

        UUID patientId = resolvePatientId(currentUser.getUsername());
        Appointment appointment = bookAppointmentUseCase.execute(patientId, request.timeSlotId());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toDto(appointment));
    }

    @GetMapping("/appointments/{appointmentId}")
    public ResponseEntity<AppointmentResponse> getAppointment(
            @PathVariable UUID appointmentId,
            @AuthenticationPrincipal UserDetails currentUser) {

        UUID patientId = resolvePatientId(currentUser.getUsername());
        Appointment appointment = getAppointmentUseCase.findById(appointmentId, patientId);
        return ResponseEntity.ok(toDto(appointment));
    }

    @GetMapping("/patients/me/appointments")
    public ResponseEntity<List<AppointmentResponse>> listMyAppointments(
            @AuthenticationPrincipal UserDetails currentUser) {

        UUID patientId = resolvePatientId(currentUser.getUsername());
        List<AppointmentResponse> response = getAppointmentUseCase.findAllForPatient(patientId)
                .stream()
                .map(this::toDto)
                .toList();
        return ResponseEntity.ok(response);
    }

    private UUID resolvePatientId(String email) {
        return patientRepository.findByEmail(email)
                .orElseThrow(() -> new java.util.NoSuchElementException("Patient not found"))
                .getId();
    }

    private AppointmentResponse toDto(Appointment a) {
        Doctor doctor = doctorRepository.findById(a.getDoctorId())
                .orElseThrow();
        TimeSlot slot = timeSlotRepository.findById(a.getTimeSlotId())
                .orElseThrow();

        return new AppointmentResponse(
                a.getId(), a.getPatientId(),
                new DoctorResponse(doctor.getId(), doctor.getFullName(),
                        doctor.getSpecialty(), doctor.getLocation()),
                new TimeSlotResponse(slot.getId(), slot.getStartDateTime(),
                        slot.getEndDateTime(), slot.getStatus().name()),
                a.getStatus().name(),
                a.getNotificationStatus().name(),
                a.getConfirmedAt()
        );
    }
}
