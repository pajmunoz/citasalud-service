package org.ups.citasalud.infrastructure.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.ups.citasalud.domain.model.Appointment;
import org.ups.citasalud.domain.model.AppointmentStatus;
import org.ups.citasalud.domain.model.Doctor;
import org.ups.citasalud.domain.model.NotificationStatus;
import org.ups.citasalud.domain.model.Patient;
import org.ups.citasalud.domain.model.SlotStatus;
import org.ups.citasalud.domain.model.TimeSlot;
import org.ups.citasalud.domain.port.DoctorRepository;
import org.ups.citasalud.domain.port.PatientRepository;
import org.ups.citasalud.domain.port.TimeSlotRepository;
import org.ups.citasalud.domain.usecase.BookAppointmentUseCase;
import org.ups.citasalud.domain.usecase.GetAppointmentUseCase;
import org.ups.citasalud.infrastructure.web.controller.AppointmentController;
import org.ups.citasalud.infrastructure.web.security.JwtAuthenticationFilter;
import org.ups.citasalud.infrastructure.web.security.JwtTokenProvider;
import org.ups.citasalud.infrastructure.web.security.PatientUserDetailsService;
import org.ups.citasalud.infrastructure.web.security.SecurityConfig;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AppointmentController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
@ActiveProfiles("test")
@DisplayName("AppointmentController Integration")
class AppointmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookAppointmentUseCase bookAppointmentUseCase;

    @MockitoBean
    private GetAppointmentUseCase getAppointmentUseCase;

    @MockitoBean
    private PatientRepository patientRepository;

    @MockitoBean
    private DoctorRepository doctorRepository;

    @MockitoBean
    private TimeSlotRepository timeSlotRepository;

    @MockitoBean
    private JwtTokenProvider tokenProvider;

    @MockitoBean
    private PatientUserDetailsService userDetailsService;

    private final UUID patientId = UUID.randomUUID();
    private final UUID doctorId = UUID.randomUUID();
    private final UUID slotId = UUID.randomUUID();
    private final UUID appointmentId = UUID.randomUUID();

    @Test
    @DisplayName("Given authenticated patient When GET /appointments/{id} Then returns 200")
    void getAppointment_authenticated_returns200() throws Exception {
        Appointment appointment = buildAppointment();
        Doctor doctor = new Doctor(doctorId, "Dr. Test", "General", "Consultorio 1", true);
        TimeSlot slot = buildSlot();

        stubPatientAndDoctorAndSlot(doctor, slot);
        when(getAppointmentUseCase.findById(any(), any())).thenReturn(appointment);

        mockMvc.perform(get("/api/v1/appointments/{id}", appointmentId)
                        .with(user("test@test.co").roles("PATIENT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }

    @Test
    @DisplayName("Given authenticated patient When GET /patients/me/appointments Then returns 200 list")
    void listMyAppointments_authenticated_returns200() throws Exception {
        Appointment appointment = buildAppointment();
        Doctor doctor = new Doctor(doctorId, "Dr. Test", "General", "Consultorio 1", true);
        TimeSlot slot = buildSlot();

        stubPatientAndDoctorAndSlot(doctor, slot);
        when(getAppointmentUseCase.findAllForPatient(any())).thenReturn(List.of(appointment));

        mockMvc.perform(get("/api/v1/patients/me/appointments")
                        .with(user("test@test.co").roles("PATIENT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("CONFIRMED"));
    }

    @Test
    @DisplayName("Given unauthenticated request When GET /appointments/{id} Then returns 401")
    void getAppointment_unauthenticated_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/appointments/{id}", appointmentId))
                .andExpect(status().isUnauthorized());
    }

    private void stubPatientAndDoctorAndSlot(Doctor doctor, TimeSlot slot) {
        Patient patient = new Patient(patientId, "Test Patient", "test@test.co",
                "hash", "+573001234567", LocalDateTime.now(), true);
        when(patientRepository.findByEmail("test@test.co")).thenReturn(Optional.of(patient));
        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(timeSlotRepository.findById(slotId)).thenReturn(Optional.of(slot));
    }

    private Appointment buildAppointment() {
        return new Appointment(appointmentId, patientId, doctorId, slotId,
                AppointmentStatus.CONFIRMED, NotificationStatus.SENT,
                LocalDateTime.now(), LocalDateTime.now());
    }

    private TimeSlot buildSlot() {
        LocalDateTime start = LocalDateTime.now().plusDays(1).withHour(9).withMinute(0);
        return new TimeSlot(slotId, doctorId, start, start.plusMinutes(30), SlotStatus.OCCUPIED, 1L);
    }
}
