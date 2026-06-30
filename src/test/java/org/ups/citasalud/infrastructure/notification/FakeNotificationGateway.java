package org.ups.citasalud.infrastructure.notification;

import org.ups.citasalud.domain.model.Appointment;
import org.ups.citasalud.domain.model.Doctor;
import org.ups.citasalud.domain.model.Patient;
import org.ups.citasalud.domain.model.TimeSlot;
import org.ups.citasalud.domain.port.NotificationGateway;
import org.ups.citasalud.domain.port.NotificationResult;

import java.util.ArrayList;
import java.util.List;

public class FakeNotificationGateway implements NotificationGateway {

    private final List<Appointment> sentNotifications = new ArrayList<>();
    private boolean shouldFail = false;

    @Override
    public NotificationResult sendBookingConfirmation(Appointment appointment, Patient patient,
                                                      Doctor doctor, TimeSlot slot) {
        if (shouldFail) {
            return NotificationResult.failed("Simulated failure");
        }
        sentNotifications.add(appointment);
        return NotificationResult.sent();
    }

    public void configureFail(boolean fail) {
        this.shouldFail = fail;
    }

    public List<Appointment> getSentNotifications() {
        return List.copyOf(sentNotifications);
    }

    public void reset() {
        sentNotifications.clear();
        shouldFail = false;
    }
}
