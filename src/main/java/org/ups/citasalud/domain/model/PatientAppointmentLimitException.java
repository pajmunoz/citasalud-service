package org.ups.citasalud.domain.model;

public class PatientAppointmentLimitException extends RuntimeException {

    public PatientAppointmentLimitException() {
        super("Ha alcanzado el límite máximo de 3 citas activas. Cancele una cita para reservar otra.");
    }
}
