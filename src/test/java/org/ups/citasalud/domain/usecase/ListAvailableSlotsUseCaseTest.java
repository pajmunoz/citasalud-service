package org.ups.citasalud.domain.usecase;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.ups.citasalud.domain.model.Doctor;
import org.ups.citasalud.domain.model.SlotStatus;
import org.ups.citasalud.domain.model.TimeSlot;
import org.ups.citasalud.domain.port.DoctorRepository;
import org.ups.citasalud.domain.port.TimeSlotRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("ListAvailableSlotsUseCase")
class ListAvailableSlotsUseCaseTest {

    private DoctorRepository doctorRepository;
    private TimeSlotRepository timeSlotRepository;
    private ListAvailableSlotsUseCase useCase;
    private final UUID doctorId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        doctorRepository = mock(DoctorRepository.class);
        timeSlotRepository = mock(TimeSlotRepository.class);
        useCase = new ListAvailableSlotsUseCase(doctorRepository, timeSlotRepository);

        Doctor doctor = new Doctor(doctorId, "Dr. Test", "General", "Loc", true);
        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
    }

    @Test
    @DisplayName("Given valid future date When listing slots Then returns available slots")
    void givenFutureDate_whenListingSlots_thenReturnsAvailableSlots() {
        // Given
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<TimeSlot> slots = List.of(
                new TimeSlot(UUID.randomUUID(), doctorId,
                        tomorrow.atTime(8, 0), tomorrow.atTime(8, 30), SlotStatus.AVAILABLE, 0L)
        );
        when(timeSlotRepository.findAvailableByDoctorAndDate(doctorId, tomorrow)).thenReturn(slots);

        // When
        List<TimeSlot> result = useCase.execute(doctorId, tomorrow);

        // Then
        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("Given past date When listing slots Then throws IllegalArgumentException")
    void givenPastDate_whenListingSlots_thenThrowsException() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        assertThatThrownBy(() -> useCase.execute(doctorId, yesterday))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Given unknown doctor When listing slots Then throws NoSuchElementException")
    void givenUnknownDoctor_whenListingSlots_thenThrowsException() {
        UUID unknownId = UUID.randomUUID();
        when(doctorRepository.findById(unknownId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> useCase.execute(unknownId, LocalDate.now().plusDays(1)))
                .isInstanceOf(NoSuchElementException.class);
    }
}
