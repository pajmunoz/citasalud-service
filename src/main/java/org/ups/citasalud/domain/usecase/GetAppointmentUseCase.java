package org.ups.citasalud.domain.usecase;

import org.ups.citasalud.domain.model.Appointment;
import org.ups.citasalud.domain.port.AppointmentRepository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

public class GetAppointmentUseCase {

    private final AppointmentRepository appointmentRepository;

    public GetAppointmentUseCase(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public Appointment findById(UUID appointmentId, UUID requestingPatientId) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new NoSuchElementException("Appointment not found: " + appointmentId));

        if (!appointment.getPatientId().equals(requestingPatientId)) {
            throw new SecurityException("Access denied: appointment belongs to a different patient");
        }

        return appointment;
    }

    public List<Appointment> findAllForPatient(UUID patientId) {
        return appointmentRepository.findFutureConfirmedByPatient(patientId);
    }
}
