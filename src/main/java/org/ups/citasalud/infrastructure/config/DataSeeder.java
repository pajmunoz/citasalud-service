package org.ups.citasalud.infrastructure.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.ups.citasalud.domain.model.SlotStatus;
import org.ups.citasalud.infrastructure.persistence.entity.PatientEntity;
import org.ups.citasalud.infrastructure.persistence.entity.TimeSlotEntity;
import org.ups.citasalud.infrastructure.persistence.repository.PatientJpaRepository;
import org.ups.citasalud.infrastructure.persistence.repository.TimeSlotJpaRepository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private static final String SEEDED_EMAIL = "paciente@citasalud.co";
    private static final String SEEDED_PHONE = "+573001234567";

    private static final UUID DOCTOR_1 = UUID.fromString("d1000000-0000-0000-0000-000000000001");
    private static final UUID DOCTOR_2 = UUID.fromString("d1000000-0000-0000-0000-000000000002");
    private static final UUID DOCTOR_3 = UUID.fromString("d1000000-0000-0000-0000-000000000003");

    private final PatientJpaRepository patientJpaRepository;
    private final TimeSlotJpaRepository timeSlotJpaRepository;
    private final PasswordEncoder passwordEncoder;
    private final String seedPassword;

    public DataSeeder(PatientJpaRepository patientJpaRepository,
                      TimeSlotJpaRepository timeSlotJpaRepository,
                      PasswordEncoder passwordEncoder,
                      @Value("${app.seed.password}") String seedPassword) {
        this.patientJpaRepository = patientJpaRepository;
        this.timeSlotJpaRepository = timeSlotJpaRepository;
        this.passwordEncoder = passwordEncoder;
        this.seedPassword = seedPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        seedPatient();
        seedTimeSlots();
    }

    private void seedPatient() {
        if (patientJpaRepository.findByEmail(SEEDED_EMAIL).isPresent()) {
            return;
        }

        PatientEntity patient = new PatientEntity(
                UUID.randomUUID(),
                "Paciente Demo",
                SEEDED_EMAIL,
                passwordEncoder.encode(seedPassword),
                SEEDED_PHONE,
                LocalDateTime.now(),
                true
        );
        patientJpaRepository.save(patient);
        log.info("Seeded patient: {}", SEEDED_EMAIL);
    }

    private void seedTimeSlots() {
        if (timeSlotJpaRepository.count() > 0) {
            log.info("Skipping time slot seeding — slots already exist");
            return;
        }

        List<UUID> doctorIds = List.of(DOCTOR_1, DOCTOR_2, DOCTOR_3);
        List<TimeSlotEntity> slots = new ArrayList<>();

        LocalDate today = LocalDate.now();
        for (int day = 1; day <= 30; day++) {
            LocalDate slotDate = today.plusDays(day);
            if (slotDate.getDayOfWeek().getValue() >= 6) continue;

            for (UUID doctorId : doctorIds) {
                LocalTime start = LocalTime.of(8, 0);
                while (start.isBefore(LocalTime.of(17, 0))) {
                    LocalDateTime startDt = slotDate.atTime(start);
                    LocalDateTime endDt = startDt.plusMinutes(30);
                    slots.add(new TimeSlotEntity(
                            UUID.randomUUID(), doctorId, startDt, endDt,
                            SlotStatus.AVAILABLE, null));
                    start = start.plusMinutes(30);
                }
            }
        }

        if (!slots.isEmpty()) {
            timeSlotJpaRepository.saveAll(slots);
            log.info("Seeded {} time slots for {} doctors over 30 days",
                    slots.size(), doctorIds.size());
        }
    }
}
