package org.ups.citasalud.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Domain Models")
class DomainModelsTest {

    @Test
    @DisplayName("Doctor: all-args constructor and getters return expected values")
    void doctor_allArgsConstructorAndGetters() {
        UUID id = UUID.randomUUID();
        Doctor doc = new Doctor(id, "Dr. Test", "Cardiología", "Consultorio 1", true);

        assertThat(doc.getId()).isEqualTo(id);
        assertThat(doc.getFullName()).isEqualTo("Dr. Test");
        assertThat(doc.getSpecialty()).isEqualTo("Cardiología");
        assertThat(doc.getLocation()).isEqualTo("Consultorio 1");
        assertThat(doc.isActive()).isTrue();
    }

    @Test
    @DisplayName("Doctor: setters update fields")
    void doctor_setters() {
        Doctor doc = new Doctor();
        UUID id = UUID.randomUUID();
        doc.setId(id);
        doc.setFullName("Dra. X");
        doc.setSpecialty("Pediatría");
        doc.setLocation("Sede Sur");
        doc.setActive(false);

        assertThat(doc.getId()).isEqualTo(id);
        assertThat(doc.getFullName()).isEqualTo("Dra. X");
        assertThat(doc.getSpecialty()).isEqualTo("Pediatría");
        assertThat(doc.getLocation()).isEqualTo("Sede Sur");
        assertThat(doc.isActive()).isFalse();
    }

    @Test
    @DisplayName("Patient: all-args constructor and getters return expected values")
    void patient_allArgsConstructorAndGetters() {
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        Patient p = new Patient(id, "Juan Pérez", "juan@test.co", "hash", "+573000000001", now, true);

        assertThat(p.getId()).isEqualTo(id);
        assertThat(p.getFullName()).isEqualTo("Juan Pérez");
        assertThat(p.getEmail()).isEqualTo("juan@test.co");
        assertThat(p.getPasswordHash()).isEqualTo("hash");
        assertThat(p.getPhoneNumber()).isEqualTo("+573000000001");
        assertThat(p.getCreatedAt()).isEqualTo(now);
        assertThat(p.isActive()).isTrue();
    }

    @Test
    @DisplayName("Patient: setters update fields")
    void patient_setters() {
        Patient p = new Patient();
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        p.setId(id);
        p.setFullName("María");
        p.setEmail("maria@test.co");
        p.setPasswordHash("bcrypt");
        p.setPhoneNumber("+57123456789");
        p.setCreatedAt(now);
        p.setActive(false);

        assertThat(p.getId()).isEqualTo(id);
        assertThat(p.getFullName()).isEqualTo("María");
        assertThat(p.getEmail()).isEqualTo("maria@test.co");
        assertThat(p.getPasswordHash()).isEqualTo("bcrypt");
        assertThat(p.getPhoneNumber()).isEqualTo("+57123456789");
        assertThat(p.getCreatedAt()).isEqualTo(now);
        assertThat(p.isActive()).isFalse();
    }

    @Test
    @DisplayName("Appointment: all-args constructor and getters return expected values")
    void appointment_allArgsConstructorAndGetters() {
        UUID id = UUID.randomUUID();
        UUID patientId = UUID.randomUUID();
        UUID doctorId = UUID.randomUUID();
        UUID slotId = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        Appointment a = new Appointment(id, patientId, doctorId, slotId,
                AppointmentStatus.CONFIRMED, NotificationStatus.SENT, now, now);

        assertThat(a.getId()).isEqualTo(id);
        assertThat(a.getPatientId()).isEqualTo(patientId);
        assertThat(a.getDoctorId()).isEqualTo(doctorId);
        assertThat(a.getTimeSlotId()).isEqualTo(slotId);
        assertThat(a.getStatus()).isEqualTo(AppointmentStatus.CONFIRMED);
        assertThat(a.getNotificationStatus()).isEqualTo(NotificationStatus.SENT);
        assertThat(a.getCreatedAt()).isEqualTo(now);
        assertThat(a.getConfirmedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("Appointment: setters update fields")
    void appointment_setters() {
        Appointment a = new Appointment();
        UUID id = UUID.randomUUID();
        UUID pid = UUID.randomUUID();
        UUID did = UUID.randomUUID();
        UUID sid = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        a.setId(id);
        a.setPatientId(pid);
        a.setDoctorId(did);
        a.setTimeSlotId(sid);
        a.setStatus(AppointmentStatus.CANCELLED);
        a.setNotificationStatus(NotificationStatus.FAILED);
        a.setCreatedAt(now);
        a.setConfirmedAt(now);

        assertThat(a.getId()).isEqualTo(id);
        assertThat(a.getPatientId()).isEqualTo(pid);
        assertThat(a.getDoctorId()).isEqualTo(did);
        assertThat(a.getTimeSlotId()).isEqualTo(sid);
        assertThat(a.getStatus()).isEqualTo(AppointmentStatus.CANCELLED);
        assertThat(a.getNotificationStatus()).isEqualTo(NotificationStatus.FAILED);
        assertThat(a.getCreatedAt()).isEqualTo(now);
        assertThat(a.getConfirmedAt()).isEqualTo(now);
    }

    @Test
    @DisplayName("TimeSlot: all-args constructor and getters return expected values")
    void timeSlot_allArgsConstructorAndGetters() {
        UUID id = UUID.randomUUID();
        UUID doctorId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        LocalDateTime end = start.plusMinutes(30);

        TimeSlot ts = new TimeSlot(id, doctorId, start, end, SlotStatus.AVAILABLE, 0L);

        assertThat(ts.getId()).isEqualTo(id);
        assertThat(ts.getDoctorId()).isEqualTo(doctorId);
        assertThat(ts.getStartDateTime()).isEqualTo(start);
        assertThat(ts.getEndDateTime()).isEqualTo(end);
        assertThat(ts.getStatus()).isEqualTo(SlotStatus.AVAILABLE);
        assertThat(ts.getVersion()).isEqualTo(0L);
    }

    @Test
    @DisplayName("TimeSlot: setters update fields")
    void timeSlot_setters() {
        TimeSlot ts = new TimeSlot();
        UUID id = UUID.randomUUID();
        UUID doctorId = UUID.randomUUID();
        LocalDateTime start = LocalDateTime.now().plusDays(2);
        LocalDateTime end = start.plusMinutes(30);

        ts.setId(id);
        ts.setDoctorId(doctorId);
        ts.setStartDateTime(start);
        ts.setEndDateTime(end);
        ts.setStatus(SlotStatus.OCCUPIED);
        ts.setVersion(1L);

        assertThat(ts.getId()).isEqualTo(id);
        assertThat(ts.getDoctorId()).isEqualTo(doctorId);
        assertThat(ts.getStartDateTime()).isEqualTo(start);
        assertThat(ts.getEndDateTime()).isEqualTo(end);
        assertThat(ts.getStatus()).isEqualTo(SlotStatus.OCCUPIED);
        assertThat(ts.getVersion()).isEqualTo(1L);
    }

    @Test
    @DisplayName("SlotNotAvailableException: getMessage returns the message")
    void slotNotAvailableException_getMessage() {
        SlotNotAvailableException ex = new SlotNotAvailableException("slot ocupado");
        assertThat(ex.getMessage()).isEqualTo("slot ocupado");
        assertThat(ex).isInstanceOf(RuntimeException.class);
    }

    @Test
    @DisplayName("PatientAppointmentLimitException: has default message")
    void patientAppointmentLimitException_hasDefaultMessage() {
        PatientAppointmentLimitException ex = new PatientAppointmentLimitException();
        assertThat(ex.getMessage()).contains("límite");
        assertThat(ex).isInstanceOf(RuntimeException.class);
    }
}
