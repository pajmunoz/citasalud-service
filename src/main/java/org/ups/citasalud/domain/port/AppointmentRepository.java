package org.ups.citasalud.domain.port;

import org.ups.citasalud.domain.model.Appointment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AppointmentRepository {

    Appointment save(Appointment appointment);

    List<Appointment> findFutureConfirmedByPatient(UUID patientId);

    Optional<Appointment> findById(UUID appointmentId);
}
