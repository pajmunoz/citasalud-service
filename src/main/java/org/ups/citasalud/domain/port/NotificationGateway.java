package org.ups.citasalud.domain.port;

import org.ups.citasalud.domain.model.Appointment;
import org.ups.citasalud.domain.model.Doctor;
import org.ups.citasalud.domain.model.Patient;
import org.ups.citasalud.domain.model.TimeSlot;

public interface NotificationGateway {

    NotificationResult sendBookingConfirmation(Appointment appointment, Patient patient,
                                               Doctor doctor, TimeSlot slot);
}
