package org.ups.citasalud.infrastructure.persistence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.ups.citasalud.domain.model.SlotStatus;
import org.ups.citasalud.domain.model.TimeSlot;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import(TimeSlotRepositoryAdapter.class)
@DisplayName("TimeSlotRepositoryAdapter Integration")
class TimeSlotRepositoryAdapterTest {

    @Autowired
    private TimeSlotRepositoryAdapter adapter;

    // Doctor d1000000-0000-0000-0000-000000000001 is already seeded by data.sql

    @Test
    @DisplayName("Given available slot saved When findAvailableByDoctorAndDate Then returns it")
    @Sql(statements = {
        "INSERT INTO time_slots (id, doctor_id, start_date_time, end_date_time, status, version) " +
        "VALUES ('a1000000-0000-0000-0000-000000000001','d1000000-0000-0000-0000-000000000001'," +
        " TIMESTAMPADD(DAY, 1, CURRENT_TIMESTAMP), TIMESTAMPADD(MINUTE, 30, TIMESTAMPADD(DAY, 1, CURRENT_TIMESTAMP))," +
        " 'AVAILABLE', 0)"
    })
    void givenAvailableSlot_whenFindByDoctorAndDate_thenReturnsSlot() {
        UUID doctorId = UUID.fromString("d1000000-0000-0000-0000-000000000001");

        // When
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<TimeSlot> slots = adapter.findAvailableByDoctorAndDate(doctorId, tomorrow);

        // Then
        assertThat(slots).isNotEmpty();
        assertThat(slots).allMatch(s -> s.getStatus() == SlotStatus.AVAILABLE);
    }

    @Test
    @DisplayName("Given slot When save updates status Then persisted as OCCUPIED")
    @Sql(statements = {
        "INSERT INTO time_slots (id, doctor_id, start_date_time, end_date_time, status, version) " +
        "VALUES ('b1000000-0000-0000-0000-000000000001','d1000000-0000-0000-0000-000000000001'," +
        " TIMESTAMPADD(DAY, 2, CURRENT_TIMESTAMP), TIMESTAMPADD(MINUTE, 30, TIMESTAMPADD(DAY, 2, CURRENT_TIMESTAMP))," +
        " 'AVAILABLE', 0)"
    })
    void givenAvailableSlot_whenSaveAsOccupied_thenStatusPersisted() {
        // Given
        UUID slotId = UUID.fromString("b1000000-0000-0000-0000-000000000001");
        TimeSlot slot = adapter.findById(slotId).orElseThrow();

        // When
        slot.setStatus(SlotStatus.OCCUPIED);
        TimeSlot saved = adapter.save(slot);

        // Then
        assertThat(saved.getStatus()).isEqualTo(SlotStatus.OCCUPIED);
    }
}
