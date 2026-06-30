package org.ups.citasalud.domain.port;

import org.ups.citasalud.domain.model.Patient;

import java.util.Optional;
import java.util.UUID;

public interface PatientRepository {

    Optional<Patient> findByEmail(String email);

    Optional<Patient> findById(UUID patientId);
}
