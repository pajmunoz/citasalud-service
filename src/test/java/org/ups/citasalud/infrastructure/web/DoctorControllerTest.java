package org.ups.citasalud.infrastructure.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.ups.citasalud.domain.model.Doctor;
import org.ups.citasalud.domain.model.SlotStatus;
import org.ups.citasalud.domain.model.TimeSlot;
import org.ups.citasalud.domain.usecase.ListAvailableDoctorsUseCase;
import org.ups.citasalud.domain.usecase.ListAvailableSlotsUseCase;
import org.ups.citasalud.infrastructure.web.controller.DoctorController;
import org.ups.citasalud.infrastructure.web.security.JwtAuthenticationFilter;
import org.ups.citasalud.infrastructure.web.security.JwtTokenProvider;
import org.ups.citasalud.infrastructure.web.security.PatientUserDetailsService;
import org.ups.citasalud.infrastructure.web.security.SecurityConfig;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DoctorController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
@ActiveProfiles("test")
@DisplayName("DoctorController Integration")
class DoctorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ListAvailableDoctorsUseCase listDoctorsUseCase;

    @MockitoBean
    private ListAvailableSlotsUseCase listSlotsUseCase;

    @MockitoBean
    private JwtTokenProvider tokenProvider;

    @MockitoBean
    private PatientUserDetailsService userDetailsService;

    private final UUID doctorId = UUID.randomUUID();

    @Test
    @DisplayName("Given authenticated user When GET /doctors Then returns 200 with list")
    void givenAuthenticatedUser_whenGetDoctors_thenReturns200() throws Exception {
        // Given
        List<Doctor> doctors = List.of(
                new Doctor(doctorId, "Dra. Test", "General", "Consultorio 1", true)
        );
        when(listDoctorsUseCase.execute()).thenReturn(doctors);

        // When / Then
        mockMvc.perform(get("/api/v1/doctors").with(user("test@test.co").roles("PATIENT")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fullName").value("Dra. Test"))
                .andExpect(jsonPath("$[0].specialty").value("General"))
                .andExpect(jsonPath("$[0].location").value("Consultorio 1"));
    }

    @Test
    @DisplayName("Given unauthenticated When GET /doctors Then returns 401")
    void givenUnauthenticated_whenGetDoctors_thenReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/doctors"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Given authenticated user When GET slots Then returns available slots")
    void givenAuthenticatedUser_whenGetSlots_thenReturnsSlots() throws Exception {
        // Given
        LocalDateTime start = LocalDateTime.now().plusDays(1);
        List<TimeSlot> slots = List.of(
                new TimeSlot(UUID.randomUUID(), doctorId, start, start.plusMinutes(30),
                        SlotStatus.AVAILABLE, 0L)
        );
        when(listSlotsUseCase.execute(any(), any())).thenReturn(slots);

        // When / Then
        mockMvc.perform(get("/api/v1/doctors/{id}/slots", doctorId)
                        .with(user("test@test.co").roles("PATIENT"))
                        .param("date", LocalDateTime.now().plusDays(1).toLocalDate().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"));
    }
}
