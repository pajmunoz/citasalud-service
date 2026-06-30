package org.ups.citasalud.domain.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.ups.citasalud.domain.model.Appointment;
import org.ups.citasalud.domain.model.AppointmentStatus;
import org.ups.citasalud.domain.model.NotificationStatus;
import org.ups.citasalud.domain.port.AppointmentRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("GetAppointmentUseCase")
class GetAppointmentUseCaseTest {

    private AppointmentRepository appointmentRepository;
    private GetAppointmentUseCase useCase;

    private final UUID patientId = UUID.randomUUID();
    private final UUID appointmentId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        appointmentRepository = mock(AppointmentRepository.class);
        useCase = new GetAppointmentUseCase(appointmentRepository);
    }

    @Test
    @DisplayName("Given existing appointment owned by requesting patient When findById Then returns appointment")
    void findById_existingOwnedAppointment_returnsIt() {
        Appointment appointment = buildAppointment(patientId);
        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.of(appointment));

        Appointment result = useCase.findById(appointmentId, patientId);

        assertThat(result.getId()).isEqualTo(appointmentId);
        assertThat(result.getPatientId()).isEqualTo(patientId);
    }

    @Test
    @DisplayName("Given non-existent appointment When findById Then throws NoSuchElementException")
    void findById_appointmentNotFound_throwsNoSuchElement() {
        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.findById(appointmentId, patientId))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessageContaining(appointmentId.toString());
    }

    @Test
    @DisplayName("Given appointment owned by different patient When findById Then throws SecurityException")
    void findById_differentPatient_throwsSecurityException() {
        UUID anotherPatientId = UUID.randomUUID();
        Appointment appointment = buildAppointment(anotherPatientId);
        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.of(appointment));

        assertThatThrownBy(() -> useCase.findById(appointmentId, patientId))
                .isInstanceOf(SecurityException.class)
                .hasMessageContaining("Access denied");
    }

    @Test
    @DisplayName("Given patient has appointments When findAllForPatient Then returns them")
    void findAllForPatient_returnsList() {
        List<Appointment> appointments = List.of(buildAppointment(patientId));
        when(appointmentRepository.findFutureConfirmedByPatient(patientId)).thenReturn(appointments);

        List<Appointment> result = useCase.findAllForPatient(patientId);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getPatientId()).isEqualTo(patientId);
    }

    private Appointment buildAppointment(UUID pid) {
        return new Appointment(appointmentId, pid, UUID.randomUUID(), UUID.randomUUID(),
                AppointmentStatus.CONFIRMED, NotificationStatus.SENT,
                LocalDateTime.now(), LocalDateTime.now());
    }
}
