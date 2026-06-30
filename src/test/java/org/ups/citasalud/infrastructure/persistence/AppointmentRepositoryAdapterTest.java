package org.ups.citasalud.infrastructure.persistence;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.ups.citasalud.domain.model.Appointment;
import org.ups.citasalud.domain.model.AppointmentStatus;
import org.ups.citasalud.domain.model.NotificationStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@Import(AppointmentRepositoryAdapter.class)
@DisplayName("AppointmentRepositoryAdapter Integration")
class AppointmentRepositoryAdapterTest {

    @Autowired
    private AppointmentRepositoryAdapter adapter;

    // Doctor d1000000-0000-0000-0000-000000000001 is pre-seeded by data.sql

    @Test
    @DisplayName("Given new appointment When save Then persisted and findById returns it")
    @Sql(statements = {
        "INSERT INTO patients (id, full_name, email, password_hash, phone_number, created_at, active) " +
        "VALUES ('c1000000-0000-0000-0000-000000000001','Test Patient','test@adapter.co','hash','+573001234567',CURRENT_TIMESTAMP,true)",
        "INSERT INTO time_slots (id, doctor_id, start_date_time, end_date_time, status, version) " +
        "VALUES ('e1000000-0000-0000-0000-000000000001','d1000000-0000-0000-0000-000000000001'," +
        " TIMESTAMPADD(DAY, 3, CURRENT_TIMESTAMP), TIMESTAMPADD(MINUTE, 30, TIMESTAMPADD(DAY, 3, CURRENT_TIMESTAMP)),'OCCUPIED',1)"
    })
    void save_newAppointment_persistsAndFindByIdReturnsIt() {
        UUID id = UUID.randomUUID();
        UUID patientId = UUID.fromString("c1000000-0000-0000-0000-000000000001");
        UUID doctorId = UUID.fromString("d1000000-0000-0000-0000-000000000001");
        UUID slotId = UUID.fromString("e1000000-0000-0000-0000-000000000001");
        LocalDateTime now = LocalDateTime.now();

        Appointment appointment = new Appointment(id, patientId, doctorId, slotId,
                AppointmentStatus.CONFIRMED, NotificationStatus.SENT, now, now);

        Appointment saved = adapter.save(appointment);
        assertThat(saved.getId()).isEqualTo(id);
        assertThat(saved.getStatus()).isEqualTo(AppointmentStatus.CONFIRMED);

        Optional<Appointment> found = adapter.findById(id);
        assertThat(found).isPresent();
        assertThat(found.get().getPatientId()).isEqualTo(patientId);
    }

    @Test
    @DisplayName("Given no appointment When findById with unknown id Then returns empty")
    void findById_unknownId_returnsEmpty() {
        Optional<Appointment> result = adapter.findById(UUID.randomUUID());
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Given confirmed future appointment When findFutureConfirmedByPatient Then returns it")
    @Sql(statements = {
        "INSERT INTO patients (id, full_name, email, password_hash, phone_number, created_at, active) " +
        "VALUES ('c2000000-0000-0000-0000-000000000001','Patient2','patient2@adapter.co','hash','+573001111111',CURRENT_TIMESTAMP,true)",
        "INSERT INTO time_slots (id, doctor_id, start_date_time, end_date_time, status, version) " +
        "VALUES ('e2000000-0000-0000-0000-000000000001','d1000000-0000-0000-0000-000000000001'," +
        " TIMESTAMPADD(DAY, 5, CURRENT_TIMESTAMP), TIMESTAMPADD(MINUTE, 30, TIMESTAMPADD(DAY, 5, CURRENT_TIMESTAMP)),'OCCUPIED',1)",
        "INSERT INTO appointments (id, patient_id, doctor_id, time_slot_id, status, notification_status, created_at, confirmed_at) " +
        "VALUES ('f1000000-0000-0000-0000-000000000001','c2000000-0000-0000-0000-000000000001'," +
        "'d1000000-0000-0000-0000-000000000001','e2000000-0000-0000-0000-000000000001','CONFIRMED','SENT',CURRENT_TIMESTAMP,CURRENT_TIMESTAMP)"
    })
    void findFutureConfirmedByPatient_confirmedFutureAppointment_returnsIt() {
        UUID patientId = UUID.fromString("c2000000-0000-0000-0000-000000000001");

        List<Appointment> results = adapter.findFutureConfirmedByPatient(patientId);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).getStatus()).isEqualTo(AppointmentStatus.CONFIRMED);
    }
}
