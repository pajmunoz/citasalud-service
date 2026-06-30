package org.ups.citasalud.domain.usecase;

import org.ups.citasalud.domain.model.Doctor;
import org.ups.citasalud.domain.port.DoctorRepository;

import java.util.List;

public class ListAvailableDoctorsUseCase {

    private final DoctorRepository doctorRepository;

    public ListAvailableDoctorsUseCase(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    public List<Doctor> execute() {
        return doctorRepository.findAllActive();
    }
}
