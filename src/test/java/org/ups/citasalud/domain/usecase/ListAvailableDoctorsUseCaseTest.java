package org.ups.citasalud.domain.usecase;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.ups.citasalud.domain.model.Doctor;
import org.ups.citasalud.domain.port.DoctorRepository;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("ListAvailableDoctorsUseCase")
class ListAvailableDoctorsUseCaseTest {

    private final DoctorRepository doctorRepository = mock(DoctorRepository.class);
    private final ListAvailableDoctorsUseCase useCase =
            new ListAvailableDoctorsUseCase(doctorRepository);

    @Test
    @DisplayName("Given active doctors exist When executed Then returns only active doctors")
    void givenActiveDoctors_whenExecuted_thenReturnsActiveDoctors() {
        // Given
        List<Doctor> active = List.of(
                new Doctor(UUID.randomUUID(), "Dr. A", "General", "Loc A", true),
                new Doctor(UUID.randomUUID(), "Dr. B", "Pediatría", "Loc B", true)
        );
        when(doctorRepository.findAllActive()).thenReturn(active);

        // When
        List<Doctor> result = useCase.execute();

        // Then
        assertThat(result).hasSize(2);
        assertThat(result).allMatch(Doctor::isActive);
    }

    @Test
    @DisplayName("Given no doctors When executed Then returns empty list")
    void givenNoDoctors_whenExecuted_thenReturnsEmptyList() {
        when(doctorRepository.findAllActive()).thenReturn(List.of());
        assertThat(useCase.execute()).isEmpty();
    }
}
