package org.ups.citasalud.domain.usecase;

import org.ups.citasalud.domain.model.Appointment;
import org.ups.citasalud.domain.model.AppointmentStatus;
import org.ups.citasalud.domain.model.Doctor;
import org.ups.citasalud.domain.model.NotificationStatus;
import org.ups.citasalud.domain.model.Patient;
import org.ups.citasalud.domain.model.PatientAppointmentLimitException;
import org.ups.citasalud.domain.model.SlotNotAvailableException;
import org.ups.citasalud.domain.model.SlotStatus;
import org.ups.citasalud.domain.model.TimeSlot;
import org.ups.citasalud.domain.port.AppointmentRepository;
import org.ups.citasalud.domain.port.DoctorRepository;
import org.ups.citasalud.domain.port.NotificationGateway;
import org.ups.citasalud.domain.port.NotificationResult;
import org.ups.citasalud.domain.port.PatientRepository;
import org.ups.citasalud.domain.port.TimeSlotRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

public class BookAppointmentUseCase {

    private static final int MAX_ACTIVE_APPOINTMENTS = 3;

    private final AppointmentRepository appointmentRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final NotificationGateway notificationGateway;

    public BookAppointmentUseCase(AppointmentRepository appointmentRepository,
                                   TimeSlotRepository timeSlotRepository,
                                   DoctorRepository doctorRepository,
                                   PatientRepository patientRepository,
                                   NotificationGateway notificationGateway) {
        this.appointmentRepository = appointmentRepository;
        this.timeSlotRepository = timeSlotRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.notificationGateway = notificationGateway;
    }

    public Appointment execute(UUID patientId, UUID timeSlotId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new NoSuchElementException("Patient not found: " + patientId));

        List<Appointment> active = appointmentRepository.findFutureConfirmedByPatient(patientId);
        if (active.size() >= MAX_ACTIVE_APPOINTMENTS) {
            throw new PatientAppointmentLimitException();
        }

        TimeSlot slot = timeSlotRepository.findById(timeSlotId)
                .orElseThrow(() -> new SlotNotAvailableException("El turno seleccionado no existe."));

        if (slot.getStatus() != SlotStatus.AVAILABLE) {
            throw new SlotNotAvailableException();
        }

        if (slot.getStartDateTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("No se puede reservar un turno en el pasado.");
        }

        Doctor doctor = doctorRepository.findById(slot.getDoctorId())
                .orElseThrow(() -> new NoSuchElementException("Doctor not found: " + slot.getDoctorId()));

        slot.setStatus(SlotStatus.OCCUPIED);
        timeSlotRepository.save(slot);

        LocalDateTime now = LocalDateTime.now();
        Appointment appointment = new Appointment(
                UUID.randomUUID(), patientId, doctor.getId(), timeSlotId,
                AppointmentStatus.CONFIRMED, NotificationStatus.PENDING, now, now
        );
        appointment = appointmentRepository.save(appointment);

        NotificationResult result = notificationGateway.sendBookingConfirmation(
                appointment, patient, doctor, slot);
        appointment.setNotificationStatus(
                result.isSuccess() ? NotificationStatus.SENT : NotificationStatus.FAILED);
        appointment = appointmentRepository.save(appointment);

        return appointment;
    }
}
