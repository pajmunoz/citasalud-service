package org.ups.citasalud.domain.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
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
import org.ups.citasalud.infrastructure.notification.FakeNotificationGateway;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("BookAppointmentUseCase")
class BookAppointmentUseCaseTest {

    private AppointmentRepository appointmentRepository;
    private TimeSlotRepository timeSlotRepository;
    private DoctorRepository doctorRepository;
    private PatientRepository patientRepository;
    private FakeNotificationGateway notificationGateway;
    private BookAppointmentUseCase useCase;

    private final UUID patientId = UUID.randomUUID();
    private final UUID doctorId = UUID.randomUUID();
    private final UUID slotId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        appointmentRepository = mock(AppointmentRepository.class);
        timeSlotRepository = mock(TimeSlotRepository.class);
        doctorRepository = mock(DoctorRepository.class);
        patientRepository = mock(PatientRepository.class);
        notificationGateway = new FakeNotificationGateway();

        useCase = new BookAppointmentUseCase(
                appointmentRepository, timeSlotRepository, doctorRepository,
                patientRepository, notificationGateway);

        Patient patient = new Patient(patientId, "Test Patient", "test@test.co",
                "hash", "+573001234567", LocalDateTime.now(), true);
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));

        Doctor doctor = new Doctor(doctorId, "Dr. Test", "General",
                "Consultorio 1", true);
        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));

        when(appointmentRepository.findFutureConfirmedByPatient(patientId))
                .thenReturn(Collections.emptyList());

        when(appointmentRepository.save(any(Appointment.class)))
                .thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    @DisplayName("Given available slot When patient books Then appointment is CONFIRMED")
    void givenAvailableSlot_whenPatientBooks_thenAppointmentConfirmed() {
        // Given
        TimeSlot slot = new TimeSlot(slotId, doctorId,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusMinutes(30),
                SlotStatus.AVAILABLE, 0L);
        when(timeSlotRepository.findById(slotId)).thenReturn(Optional.of(slot));
        when(timeSlotRepository.save(any(TimeSlot.class))).thenReturn(slot);

        // When
        Appointment result = useCase.execute(patientId, slotId);

        // Then
        assertThat(result.getStatus()).isEqualTo(AppointmentStatus.CONFIRMED);
        assertThat(result.getPatientId()).isEqualTo(patientId);
        assertThat(result.getDoctorId()).isEqualTo(doctorId);
        assertThat(notificationGateway.getSentNotifications()).hasSize(1);
    }

    @Test
    @DisplayName("Given occupied slot When patient books Then SlotNotAvailableException is thrown")
    void givenOccupiedSlot_whenPatientBooks_thenSlotNotAvailableException() {
        // Given
        TimeSlot slot = new TimeSlot(slotId, doctorId,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusMinutes(30),
                SlotStatus.OCCUPIED, 0L);
        when(timeSlotRepository.findById(slotId)).thenReturn(Optional.of(slot));

        // When / Then
        assertThatThrownBy(() -> useCase.execute(patientId, slotId))
                .isInstanceOf(SlotNotAvailableException.class);
    }

    @Test
    @DisplayName("Given patient at limit When books Then PatientAppointmentLimitException")
    void givenPatientAtLimit_whenBooks_thenLimitException() {
        // Given
        List<Appointment> active = List.of(
                mockAppointment(), mockAppointment(), mockAppointment());
        when(appointmentRepository.findFutureConfirmedByPatient(patientId)).thenReturn(active);

        // When / Then
        assertThatThrownBy(() -> useCase.execute(patientId, slotId))
                .isInstanceOf(PatientAppointmentLimitException.class);
    }

    @Test
    @DisplayName("Given WhatsApp fails When appointment booked Then status is FAILED but appointment CONFIRMED")
    void givenWhatsAppFails_whenBooked_thenAppointmentConfirmedWithFailedNotification() {
        // Given
        notificationGateway.configureFail(true);
        TimeSlot slot = new TimeSlot(slotId, doctorId,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusMinutes(30),
                SlotStatus.AVAILABLE, 0L);
        when(timeSlotRepository.findById(slotId)).thenReturn(Optional.of(slot));
        when(timeSlotRepository.save(any(TimeSlot.class))).thenReturn(slot);

        // When
        Appointment result = useCase.execute(patientId, slotId);

        // Then
        assertThat(result.getStatus()).isEqualTo(AppointmentStatus.CONFIRMED);
        assertThat(result.getNotificationStatus()).isEqualTo(NotificationStatus.FAILED);
    }

    private Appointment mockAppointment() {
        return new Appointment(UUID.randomUUID(), patientId, doctorId, UUID.randomUUID(),
                AppointmentStatus.CONFIRMED, NotificationStatus.SENT,
                LocalDateTime.now(), LocalDateTime.now());
    }
}
