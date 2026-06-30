package org.ups.citasalud.domain.port;

import org.ups.citasalud.domain.model.Doctor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DoctorRepository {

    List<Doctor> findAllActive();

    Optional<Doctor> findById(UUID doctorId);
}
