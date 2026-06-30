---

description: "Task list for feature: Reserva de Cita en Línea 24/7"
---

# Tasks: Reserva de Cita en Línea 24/7

**Input**: Design documents from `specs/001-reserva-cita-online/`

**Prerequisites**: plan.md ✅ · spec.md ✅ · research.md ✅ · data-model.md ✅ · contracts/ ✅

**Tests**: Tests are MANDATORY per the project constitution (Principle II: BDD Testing Strategy).
Unit, integration, and functional BDD tests MUST be included for every feature — they are not optional.

**Organization**: Tasks are grouped by user story to enable independent implementation and
testing of each story.

## Format: `[ID] [P?] [Story?] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1, US2, US3)
- Include exact file paths in descriptions

## Path Conventions

- Domain layer: `src/main/java/org/ups/citasalud/domain/`
- Infrastructure layer: `src/main/java/org/ups/citasalud/infrastructure/`
- Unit tests: `src/test/java/org/ups/citasalud/domain/`
- Integration tests: `src/test/java/org/ups/citasalud/infrastructure/`
- Functional tests: `src/test/java/org/ups/citasalud/functional/`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Project initialization, tooling, database seed files, and OpenAPI code generation

- [X] T001 Create Clean Architecture package structure per plan.md:
  `src/main/java/org/ups/citasalud/domain/{model,port,usecase}/` and
  `src/main/java/org/ups/citasalud/infrastructure/{persistence/{entity,repository,mapper},notification,web/{controller,security},config}/`
- [X] T002 Add and configure `org.openapitools.generator` plugin (version `7.12.0`) in `build.gradle`:
  ```groovy
  plugins {
      id 'org.openapitools.generator' version '7.12.0'
  }
  openApiGenerate {
      generatorName  = "spring"
      library        = "spring-boot"
      inputSpec      = "$rootDir/src/main/resources/openapi/citasalud-api.yml"
      outputDir      = "$buildDir/generated/openapi"
      apiPackage     = "org.ups.citasalud.infrastructure.web.api"
      modelPackage   = "org.ups.citasalud.infrastructure.web.dto"
      configOptions  = [
          interfaceOnly    : "true",
          useSpringBoot3   : "true",
          apiNameSuffix    : "Api",      // ensures AuthApi, DoctorsApi, AppointmentsApi, PatientsApi
          dateLibrary      : "java8-localdatetime"
      ]
  }
  sourceSets.main.java.srcDir "$buildDir/generated/openapi/src/main/java"
  compileJava.dependsOn tasks.openApiGenerate
  ```
  Verify that `./gradlew openApiValidate` (built-in goal of this plugin) reports zero errors
- [X] T003 [P] Copy OpenAPI contract to `src/main/resources/openapi/citasalud-api.yml`
  (source: `specs/001-reserva-cita-online/contracts/citasalud-api.yml`)
- [X] T004 [P] Configure JaCoCo in `build.gradle`: add `jacoco` plugin, set
  `jacocoTestReport` to generate HTML+XML in `build/reports/jacoco/test/`,
  add `jacocoTestCoverageVerification` task with per-class > 80% and global ≥ 80% thresholds;
  exclude `build/generated/**` and `**/*Application*` from measurement;
  make `check` depend on `jacocoTestCoverageVerification`
- [X] T005 [P] Create `src/main/resources/db/schema.sql` with `CREATE TABLE IF NOT EXISTS`
  DDL for `patients`, `doctors`, `time_slots` (include `version BIGINT NOT NULL DEFAULT 0`
  for optimistic locking), and `appointments`; set `spring.sql.init.mode=always` and
  `spring.jpa.hibernate.ddl-auto=none` in `src/main/resources/application.yml`
- [X] T006 [P] Create `src/main/resources/db/data.sql` with seed `INSERT` statements:
  at least 3 active doctors with distinct specialties (e.g., Medicina General, Pediatría,
  Cardiología) each with a `location` value (e.g., "Consultorio 301 — Sede Norte"),
  time slots for each doctor covering the next 30 days at 30-minute intervals during business
  hours 08:00–17:00 (America/Bogota), and one sample patient account for manual dev testing
  and functional tests.
  **Seeded patient credentials (document in quickstart.md):**
  email=`paciente@citasalud.co`, password=`Test1234!`, phoneNumber=`+573001234567`
- [X] T007 Run `./gradlew openApiGenerate` and verify generated interfaces appear in
  `build/generated/openapi/src/main/java/org/ups/citasalud/infrastructure/web/api/`;
  confirm `./gradlew compileJava` succeeds with zero errors

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core domain objects, ports, JPA adapters, and security that ALL user stories share.

**⚠️ CRITICAL**: No user story work can begin until this phase is complete.

- [X] T008 Create domain model classes in `src/main/java/org/ups/citasalud/domain/model/`:
  `Patient.java` (id UUID, fullName String, email String, passwordHash String,
  phoneNumber String, createdAt LocalDateTime, active boolean),
  `Doctor.java` (id UUID, fullName String, specialty String, location String, active boolean),
  `SlotStatus.java` enum (AVAILABLE, OCCUPIED, BLOCKED),
  `TimeSlot.java` (id UUID, doctorId UUID, startDateTime LocalDateTime, endDateTime LocalDateTime,
  status SlotStatus, version Long),
  `AppointmentStatus.java` enum (CONFIRMED, CANCELLED),
  `NotificationStatus.java` enum (PENDING, SENT, FAILED),
  `Appointment.java` (id UUID, patientId UUID, doctorId UUID, timeSlotId UUID,
  status AppointmentStatus, notificationStatus NotificationStatus,
  createdAt LocalDateTime, confirmedAt LocalDateTime) — all pure POJOs, zero Spring/JPA imports
- [X] T009 [P] Create outbound port interfaces in `src/main/java/org/ups/citasalud/domain/port/`:
  `DoctorRepository.java` (findAllActive(): List<Doctor>, findById(UUID): Optional<Doctor>),
  `TimeSlotRepository.java` (findAvailableByDoctorAndDate(UUID, LocalDate): List<TimeSlot>,
  findById(UUID): Optional<TimeSlot>, save(TimeSlot): TimeSlot),
  `AppointmentRepository.java` (save(Appointment): Appointment,
  findFutureConfirmedByPatient(UUID): List<Appointment>, findById(UUID): Optional<Appointment>),
  `PatientRepository.java` (findByEmail(String): Optional<Patient>, findById(UUID): Optional<Patient>)
- [X] T010 [P] Create notification port and result type in `src/main/java/org/ups/citasalud/domain/port/`:
  `NotificationGateway.java` interface with method
  `sendBookingConfirmation(Appointment, Patient, Doctor, TimeSlot): NotificationResult`;
  `NotificationResult.java` record/value object (boolean success, String errorMessage)
- [X] T011 Create JPA entity classes in
  `src/main/java/org/ups/citasalud/infrastructure/persistence/entity/`:
  `PatientEntity.java`, `DoctorEntity.java`,
  `TimeSlotEntity.java` (include `@Version Long version`),
  `AppointmentEntity.java` — each annotated with `@Entity`, `@Table(name="...")`, `@Id`;
  no imports from `domain.model` in these classes
- [X] T012 [P] Create Spring Data JPA repository interfaces in
  `src/main/java/org/ups/citasalud/infrastructure/persistence/repository/`:
  `DoctorJpaRepository.java` (extends JpaRepository<DoctorEntity, UUID>, findAllByActiveTrue()),
  `TimeSlotJpaRepository.java` (findByDoctorIdAndStartDateTimeBetweenAndStatus()),
  `AppointmentJpaRepository.java` (findByPatientIdAndStatusAndConfirmedAtAfter()),
  `PatientJpaRepository.java` (findByEmail(String))
- [X] T013 [P] Create domain↔JPA mappers in
  `src/main/java/org/ups/citasalud/infrastructure/persistence/mapper/`:
  `DoctorMapper.java`, `TimeSlotMapper.java`, `AppointmentMapper.java`, `PatientMapper.java`
  — each with static `toDomain(Entity): DomainObject` and `toEntity(DomainObject): Entity` methods
- [X] T014 [P] Create adapter classes implementing domain port interfaces in
  `src/main/java/org/ups/citasalud/infrastructure/persistence/`:
  `DoctorRepositoryAdapter.java`, `TimeSlotRepositoryAdapter.java`,
  `AppointmentRepositoryAdapter.java`, `PatientRepositoryAdapter.java`
  — each annotated `@Component`, wraps a JPA repository + mapper
- [X] T015 [P] Implement Spring Security 6.x JWT infrastructure in
  `src/main/java/org/ups/citasalud/infrastructure/web/security/`:
  `JwtTokenProvider.java` (generateToken(patientId UUID): String, validateToken(String): boolean,
  extractPatientId(String): UUID),
  `JwtAuthenticationFilter.java` (extends OncePerRequestFilter, reads Bearer header),
  `PatientUserDetailsService.java` (implements UserDetailsService, uses PatientRepository),
  `SecurityConfig.java` (stateless session, permit POST /api/v1/auth/login, require auth elsewhere)
- [X] T016 [P] Create test resource configuration in `src/test/resources/application-test.yml`:
  ```yaml
  spring:
    datasource:
      url: jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1
      driver-class-name: org.h2.Driver
    jpa:
      hibernate:
        ddl-auto: none          # schema owned by schema.sql — NEVER use create-drop
    sql:
      init:
        mode: always            # runs src/main/resources/db/schema.sql + data.sql
    config:
      activate:
        on-profile: test
  whatsapp:
    token: fake-token
    phone-number-id: fake-phone-id
  app:
    jwt:
      secret: test-secret-key-min-32-chars-long
      expiration: 3600
  ```
  Annotate all test classes with `@ActiveProfiles("test")` or set
  `spring.profiles.active=test` in each test resource file

**Checkpoint**: Foundation ready — user story implementation can begin.

---

## Phase 3: User Story 1 — Book Available Appointment (Priority: P1) 🎯 MVP

**Goal**: A logged-in patient can browse doctors, view available slots, and confirm a booking.
The slot is immediately locked and the appointment appears in "Mis citas".

**Independent Test**: POST /auth/login → GET /doctors → GET /doctors/{id}/slots?date=tomorrow →
POST /appointments with a valid slotId → HTTP 201 with `status: CONFIRMED`.

### Tests for User Story 1 (MANDATORY — BDD: Given/When/Then)

> **CONSTITUTION GATE: Write these tests FIRST, ensure they FAIL before implementation**

- [X] T017 [P] [US1] Write unit test `BookAppointmentUseCaseTest.java` in
  `src/test/java/org/ups/citasalud/domain/usecase/` covering:
  Given patient has fewer than 3 future confirmed appointments and slot status is AVAILABLE,
  When bookAppointment(patientId, slotId) is called,
  Then TimeSlotRepository.save() is called with status OCCUPIED and
  AppointmentRepository.save() is called with status CONFIRMED;
  mock all port interfaces via Mockito
- [X] T018 [P] [US1] Write unit test `ListAvailableDoctorsUseCaseTest.java` in
  `src/test/java/org/ups/citasalud/domain/usecase/` covering:
  Given DoctorRepository.findAllActive() returns 2 doctors,
  When listAll() is called,
  Then a list of 2 Doctor domain objects is returned
- [X] T019 [P] [US1] Write unit test `ListAvailableSlotsUseCaseTest.java` in
  `src/test/java/org/ups/citasalud/domain/usecase/` covering:
  Given TimeSlotRepository returns AVAILABLE and OCCUPIED slots for doctorId and date,
  When listAvailable(doctorId, date) is called,
  Then only AVAILABLE slots are returned
- [X] T020 [P] [US1] Write `@DataJpaTest` integration test `TimeSlotRepositoryAdapterTest.java`
  in `src/test/java/org/ups/citasalud/infrastructure/persistence/` covering:
  Given a persisted TimeSlotEntity with status AVAILABLE,
  When adapter.findAvailableByDoctorAndDate(doctorId, date) is called,
  Then the slot is returned; also assert that the `version` field exists and is 0 on creation
- [X] T021 [P] [US1] Write `@WebMvcTest` integration test `DoctorControllerTest.java` in
  `src/test/java/org/ups/citasalud/infrastructure/web/` covering:
  Given a valid JWT in the Authorization header,
  When GET /api/v1/doctors is called, Then HTTP 200 with a JSON array of doctors;
  When GET /api/v1/doctors/{id}/slots?date={tomorrow} is called,
  Then HTTP 200 with a JSON array of time slots
- [X] T022 [P] [US1] Write `@WebMvcTest` integration test `AppointmentControllerTest.java` in
  `src/test/java/org/ups/citasalud/infrastructure/web/` covering:
  Given a valid JWT and a request body with a valid timeSlotId,
  When POST /api/v1/appointments is called,
  Then HTTP 201 with an AppointmentResponse body containing status=CONFIRMED
- [X] T023 [US1] Write `@SpringBootTest` functional test `BookAppointmentFunctionalTest.java` in
  `src/test/java/org/ups/citasalud/functional/` covering US1 Acceptance Scenario 1:
  Given a registered patient authenticates via POST /api/v1/auth/login,
  When the patient calls GET /api/v1/doctors, picks a doctor, calls
  GET /api/v1/doctors/{id}/slots?date={tomorrow}, selects an AVAILABLE slot, and
  calls POST /api/v1/appointments,
  Then HTTP 201 is returned; a subsequent GET /api/v1/doctors/{id}/slots shows the slot
  as OCCUPIED

### Implementation for User Story 1

- [X] T024 [US1] Implement `ListAvailableDoctorsUseCase.java` in
  `src/main/java/org/ups/citasalud/domain/usecase/`:
  inject DoctorRepository; listAll() delegates to findAllActive()
  (depends on T009; T017 and T018 must be RED before this task)
- [X] T025 [US1] Implement `ListAvailableSlotsUseCase.java` in
  `src/main/java/org/ups/citasalud/domain/usecase/`:
  inject DoctorRepository and TimeSlotRepository; listAvailable(doctorId, date) verifies
  doctor exists then returns findAvailableByDoctorAndDate()
  (depends on T009; T019 must be RED)
- [X] T026 [US1] Implement `BookAppointmentUseCase.java` in
  `src/main/java/org/ups/citasalud/domain/usecase/`:
  inject TimeSlotRepository, AppointmentRepository, PatientRepository;
  execute(patientId, slotId): fetch slot → assert AVAILABLE → mark OCCUPIED →
  save updated slot → build Appointment(CONFIRMED, PENDING) → save appointment → return
  (depends on T009, T010; T017 must be RED)
- [X] T027 [US1] Implement `AuthController.java` in
  `src/main/java/org/ups/citasalud/infrastructure/web/controller/`
  implementing `org.ups.citasalud.infrastructure.web.api.AuthApi` (generated by openapi-generator
  with `apiNameSuffix=Api`, tag=`Auth`, operationId=`loginPatient`):
  POST /api/v1/auth/login → delegate to PatientUserDetailsService → generate JWT via
  JwtTokenProvider → return LoginResponse(token, expiresIn=28800)
- [X] T028 [US1] Implement `DoctorController.java` in
  `src/main/java/org/ups/citasalud/infrastructure/web/controller/`
  implementing `org.ups.citasalud.infrastructure.web.api.DoctorsApi` (tag=`Doctors`):
  GET /api/v1/doctors → ListAvailableDoctorsUseCase.listAll() → map to DoctorResponse list;
  GET /api/v1/doctors/{doctorId}/slots?date → ListAvailableSlotsUseCase.listAvailable() →
  map to TimeSlotResponse list
- [X] T029 [US1] Implement `AppointmentController.java` in
  `src/main/java/org/ups/citasalud/infrastructure/web/controller/`
  implementing `org.ups.citasalud.infrastructure.web.api.AppointmentsApi` (tag=`Appointments`)
  and `org.ups.citasalud.infrastructure.web.api.PatientsApi` (tag not present; verify generated
  name from operationId=`listMyAppointments`):
  POST /api/v1/appointments → BookAppointmentUseCase → HTTP 201 + AppointmentResponse;
  GET /api/v1/appointments/{id} → AppointmentRepository.findById (verify patientId ownership) →
  HTTP 200 or 403/404;
  GET /api/v1/patients/me/appointments → AppointmentRepository.findFutureConfirmedByPatient →
  HTTP 200 list
- [X] T030 [US1] Verify all US1 tests pass: `./gradlew test`
  (T017-T023 must all be GREEN; fix any failures before proceeding)

**Checkpoint**: User Story 1 fully functional — patient can complete the booking flow end-to-end.

---

## Phase 4: User Story 2 — Unavailable Slot Handling (Priority: P2)

**Goal**: When a patient confirms a slot that has just become occupied, the system returns HTTP
409 with a descriptive message and never registers a double-booking.

**Independent Test**: Book slot X as patient A (HTTP 201) → attempt to book slot X again →
HTTP 409 with `code: SLOT_NOT_AVAILABLE`; slot remains OCCUPIED, repository has exactly 1
confirmed appointment for that slot.

### Tests for User Story 2 (MANDATORY — BDD: Given/When/Then)

> **CONSTITUTION GATE: Write these tests FIRST, ensure they FAIL before implementation**

- [X] T031 [P] [US2] Add scenario to `BookAppointmentUseCaseTest.java` in
  `src/test/java/org/ups/citasalud/domain/usecase/` covering:
  Given TimeSlotRepository.save() throws OptimisticLockException (Mockito stub),
  When BookAppointmentUseCase.execute() is called,
  Then a SlotNotAvailableException is thrown (not the raw JPA exception)
- [X] T032 [P] [US2] Add scenario to `AppointmentControllerTest.java` in
  `src/test/java/org/ups/citasalud/infrastructure/web/` covering:
  Given BookAppointmentUseCase is stubbed to throw SlotNotAvailableException,
  When POST /api/v1/appointments is called,
  Then HTTP 409 is returned with an ErrorResponse body where code=SLOT_NOT_AVAILABLE
- [X] T033 [US2] Add functional test scenario to `BookAppointmentFunctionalTest.java` in
  `src/test/java/org/ups/citasalud/functional/` covering US1 Acceptance Scenario 2:
  Given slot X is booked by patient A (HTTP 201),
  When patient B (or the same patient) calls POST /api/v1/appointments with the same slotId,
  Then HTTP 409 is returned; AppointmentRepository contains exactly 1 CONFIRMED appointment
  for that slotId

### Implementation for User Story 2

- [X] T034 [US2] Create `SlotNotAvailableException.java` (unchecked) in
  `src/main/java/org/ups/citasalud/domain/model/`;
  update `BookAppointmentUseCase` to catch `OptimisticLockException` thrown by
  TimeSlotRepository.save() and rethrow as SlotNotAvailableException
  (T031 must be RED before this task)
- [X] T035 [US2] Create `GlobalExceptionHandler.java` in
  `src/main/java/org/ups/citasalud/infrastructure/web/` annotated `@RestControllerAdvice`:
  handle SlotNotAvailableException → HTTP 409 + ErrorResponse(code=SLOT_NOT_AVAILABLE,
  message="El turno seleccionado ya no está disponible. Por favor elige otro horario.");
  handle PatientAppointmentLimitException → HTTP 422;
  handle AccessDeniedException → HTTP 403; handle AuthenticationException → HTTP 401
  (T032 must be RED before this task)
- [X] T036 [US2] Create `PatientAppointmentLimitException.java` (unchecked) in
  `src/main/java/org/ups/citasalud/domain/model/`;
  add limit guard at start of `BookAppointmentUseCase.execute()`:
  call AppointmentRepository.findFutureConfirmedByPatient(patientId) → if size ≥ 3,
  throw PatientAppointmentLimitException
- [X] T037 [US2] Verify all US1+US2 tests pass: `./gradlew test`
  (T031-T033 must be GREEN; US1 tests T017-T023 must remain GREEN)

**Checkpoint**: Double-booking fully prevented; 409 response correct; US1 unaffected.

---

## Phase 5: User Story 3 — WhatsApp Booking Confirmation (Priority: P3)

**Goal**: After a successful booking, a WhatsApp message with appointment details is sent within
2 minutes. If delivery fails the appointment stays CONFIRMED and the patient sees details on screen.

**Independent Test**: Book appointment → FakeNotificationGateway records one call with doctorName,
date and time in payload → response contains `notificationStatus: SENT`.
Failure path: FakeNotificationGateway configured to throw → `notificationStatus: FAILED` →
HTTP 201 still returned, appointment CONFIRMED.

### Tests for User Story 3 (MANDATORY — BDD: Given/When/Then)

> **CONSTITUTION GATE: Write these tests FIRST, ensure they FAIL before implementation**

- [X] T038 [P] [US3] Create `FakeNotificationGateway.java` test double in
  `src/test/java/org/ups/citasalud/infrastructure/notification/`:
  implements `NotificationGateway`; has a `shouldFail` flag (default false);
  when shouldFail=true throws RuntimeException; records each call in a list accessible
  via `getSentNotifications()` for test assertions
- [X] T039 [P] [US3] Write unit test `SendBookingConfirmationUseCaseTest.java` in
  `src/test/java/org/ups/citasalud/domain/usecase/` covering:
  Scenario 1 — Given FakeNotificationGateway succeeds,
  When SendBookingConfirmationUseCase.execute(appointment, patient, doctor, slot) is called,
  Then AppointmentRepository.save() is called with notificationStatus=SENT;
  Scenario 2 — Given FakeNotificationGateway throws RuntimeException,
  When execute() is called,
  Then AppointmentRepository.save() is called with notificationStatus=FAILED
  and NO exception propagates to the caller
- [X] T040 [P] [US3] Add assertion to `AppointmentControllerTest.java` in
  `src/test/java/org/ups/citasalud/infrastructure/web/`:
  Given a successful POST /api/v1/appointments,
  When the response body is parsed,
  Then it contains a `notificationStatus` field with value SENT or FAILED (not null)
- [X] T041 [US3] Add functional test scenarios to `BookAppointmentFunctionalTest.java` in
  `src/test/java/org/ups/citasalud/functional/` using a `@TestConfiguration` bean that
  registers `FakeNotificationGateway` as the primary `NotificationGateway`:
  Scenario 1 — Given fake configured to succeed,
  When POST /api/v1/appointments succeeds,
  Then response.notificationStatus=SENT and FakeNotificationGateway.getSentNotifications() has 1 entry;
  Scenario 2 — Given fake configured to fail,
  When POST /api/v1/appointments is called,
  Then HTTP 201 is returned, response.notificationStatus=FAILED, appointment is CONFIRMED

### Implementation for User Story 3

- [X] T042 [US3] Implement `SendBookingConfirmationUseCase.java` in
  `src/main/java/org/ups/citasalud/domain/usecase/`:
  inject NotificationGateway and AppointmentRepository;
  execute(appointment, patient, doctor, slot): call gateway.sendBookingConfirmation() →
  on success: update appointment.notificationStatus=SENT, call AppointmentRepository.save();
  on any exception: log error, update notificationStatus=FAILED, call AppointmentRepository.save(),
  do NOT rethrow (T039 must be RED before this task)
- [X] T043 [US3] Integrate `SendBookingConfirmationUseCase` into `BookAppointmentUseCase`:
  inject SendBookingConfirmationUseCase via constructor; after Appointment is saved with
  CONFIRMED status, call sendBookingConfirmationUseCase.execute(appointment, patient, doctor, slot)
  (depends on T042)
- [X] T044 [US3] Implement `WhatsAppNotificationAdapter.java` in
  `src/main/java/org/ups/citasalud/infrastructure/notification/`
  implementing `NotificationGateway`:
  HTTP POST to `https://graph.facebook.com/v18.0/{phoneNumberId}/messages` with
  `Authorization: Bearer {token}`; read `whatsapp.token` and `whatsapp.phone-number-id`
  from application properties via `@Value`; annotated `@Component @Primary`
- [X] T045 [US3] Add WhatsApp configuration to `src/main/resources/application.yml`:
  `whatsapp.token: ${WHATSAPP_TOKEN}` and `whatsapp.phone-number-id: ${WHATSAPP_PHONE_NUMBER_ID}`;
  in `src/test/resources/application-test.yml`: register `FakeNotificationGateway` as `@Primary`
  bean so `WhatsAppNotificationAdapter` is not invoked during tests
- [X] T046 [US3] Verify all US1+US2+US3 tests pass: `./gradlew test`
  (T038-T041 must be GREEN; all prior tests must remain GREEN)

**Checkpoint**: All 3 user stories independently functional, tested, and integrated.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Input validation, security edge cases, coverage enforcement, and acceptance sign-off

- [X] T047 [P] Add past-date validation: ensure GET /doctors/{id}/slots?date with a past date
  returns HTTP 400; add `@Validated` to DoctorController; add test case for this scenario
  in `DoctorControllerTest.java` in `src/test/java/org/ups/citasalud/infrastructure/web/`
- [X] T048 [P] Write `SecurityTest.java` in `src/test/java/org/ups/citasalud/infrastructure/web/`
  covering: Given no Authorization header, When any protected endpoint is called,
  Then HTTP 401 is returned with an appropriate ErrorResponse
- [X] T049 Run full test suite with coverage enforcement:
  `./gradlew clean test jacocoTestReport jacocoTestCoverageVerification` — build MUST succeed;
  open `build/reports/jacoco/test/html/index.html` and confirm no class under
  `org/ups/citasalud/domain/` or `org/ups/citasalud/infrastructure/` is below 80% coverage
- [X] T050 [P] Validate OpenAPI contract: `./gradlew openApiValidate`; confirm zero validation errors;
  ensure generated sources in `build/generated/` were not manually modified
- [X] T051 Run quickstart.md acceptance sign-off end-to-end against `./gradlew bootRun`:
  complete all 8 scenarios in the acceptance checklist table and mark each row pass/fail

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — start immediately
- **Foundational (Phase 2)**: Depends on Setup complete (T001–T007) — BLOCKS all user stories
- **User Story 1 (Phase 3)**: Depends on Foundational complete (T008–T016)
- **User Story 2 (Phase 4)**: Depends on US1 implementation complete (T024–T029)
- **User Story 3 (Phase 5)**: Depends on US1 implementation complete (T024–T029); independent of US2
- **Polish (Phase 6)**: Depends on all user stories complete

### User Story Dependencies

- **US1 (P1)**: Can start after Foundational — no story dependencies
- **US2 (P2)**: Depends on US1 (extends BookAppointmentUseCase; GlobalExceptionHandler from US1)
- **US3 (P3)**: Depends on US1 (extends BookAppointmentUseCase); can run in parallel with US2

### Within Each User Story

- Tests MUST be written FIRST and FAIL before implementation begins (BDD constitution gate)
- Domain model before ports before use cases
- Use cases before controllers
- Core implementation before integration into companion use cases
- All story tests GREEN before proceeding to next phase

### Parallel Opportunities

- T003, T004, T005, T006 (Setup) — run in parallel
- T009, T010, T012, T013, T014, T015, T016 (Foundational) — run in parallel
- T017, T018, T019, T020, T021, T022 (US1 tests) — run in parallel
- T024, T025 (US1 independent use cases) — run in parallel
- T031, T032 (US2 tests) — run in parallel
- T038, T039, T040 (US3 tests) — run in parallel
- US2 (T031–T037) and US3 (T038–T046) — run in parallel once US1 complete
- T047, T048, T050 (Polish) — run in parallel

---

## Parallel Example: User Story 1 Tests

```bash
# Launch all US1 unit tests together (no Spring context — fastest):
Task: "BookAppointmentUseCaseTest     → src/test/java/.../domain/usecase/"
Task: "ListAvailableDoctorsUseCaseTest → src/test/java/.../domain/usecase/"
Task: "ListAvailableSlotsUseCaseTest   → src/test/java/.../domain/usecase/"

# Launch all US1 integration tests together (Spring slice context):
Task: "TimeSlotRepositoryAdapterTest  → @DataJpaTest"
Task: "DoctorControllerTest           → @WebMvcTest"
Task: "AppointmentControllerTest      → @WebMvcTest"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1: Setup (T001–T007)
2. Complete Phase 2: Foundational (T008–T016) — BLOCKS all stories
3. Write US1 tests (T017–T023) — verify they FAIL
4. Implement US1 (T024–T029) — verify tests go GREEN
5. **STOP and VALIDATE**: `./gradlew test` — US1 fully green
6. Run quickstart.md Steps 1–3 manually against `./gradlew bootRun`

### Incremental Delivery

1. MVP: Setup + Foundational + US1 → patient can book appointments
2. Add US2 → double-booking prevented; 409 responses correct
3. Add US3 (parallel with US2) → WhatsApp confirmations delivered
4. Polish → coverage gates enforced, contract validated, acceptance signed off

### Parallel Team Strategy (after Foundational complete)

- **Dev A**: US1 (P1) — core booking flow
- **Dev B**: US2 (P2) — conflict handling (can start once US1 use cases exist at T026)
- **Dev C**: US3 (P3) — notification infrastructure (can start once US1 complete at T030)

---

## Notes

- `[P]` tasks = operate on distinct files with no dependency on incomplete sibling tasks
- BDD Given/When/Then structure MUST appear in each test method name or its Javadoc
- Tests MUST FAIL before implementation begins — never write a passing test first
- Never edit any file under `build/generated/` — regenerate via `./gradlew openApiGenerate`
- `src/main/resources/db/schema.sql` is the DDL source of truth; JPA `ddl-auto=none`
- Commit after each phase checkpoint: T030 (US1), T037 (US2), T046 (US3), T051 (acceptance)
- JaCoCo exclusions must be configured in T004 before any coverage gate runs in T049
