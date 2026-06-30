# Data Model: Reserva de Cita en Línea 24/7

**Feature**: 001-reserva-cita-online
**Date**: 2026-06-29
**Layer**: Domain model (`domain/model/`) — framework-free POJOs

---

## Entities

### Patient

Represents a registered user of the health appointment system.

| Field | Type | Constraints | Notes |
|-------|------|-------------|-------|
| id | UUID | PK, not null | Generated on creation |
| fullName | String | not null, max 200 | |
| email | String | not null, unique, valid email | Used for login |
| passwordHash | String | not null | bcrypt, cost 12 |
| phoneNumber | String | not null, E.164 format | WhatsApp-registered number |
| createdAt | LocalDateTime | not null | UTC; set on creation |
| active | boolean | not null, default true | Soft-delete flag |

**Business rules**:
- Email MUST be unique across all patients.
- `phoneNumber` MUST be stored in E.164 format (e.g., `+573001234567`).
- A patient may not hold more than 3 future confirmed appointments simultaneously.

---

### Doctor

Represents a healthcare professional whose appointments can be booked. **Read-only** for
this feature — managed by a separate administrative feature.

| Field | Type | Constraints | Notes |
|-------|------|-------------|-------|
| id | UUID | PK, not null | |
| fullName | String | not null, max 200 | |
| specialty | String | not null, max 100 | e.g., "Medicina General" |
| location | String | not null, max 300 | Physical address or room; included in WhatsApp confirmation (FR-007) |
| active | boolean | not null, default true | Only active doctors appear |

---

### TimeSlot

Represents a single bookable time block within a doctor's schedule.

| Field | Type | Constraints | Notes |
|-------|------|-------------|-------|
| id | UUID | PK, not null | |
| doctorId | UUID | not null, FK → Doctor | |
| startDateTime | LocalDateTime | not null | Timezone: America/Bogota stored as UTC |
| endDateTime | LocalDateTime | not null | Must be after startDateTime |
| status | SlotStatus | not null, default AVAILABLE | See enum below |
| version | Long | not null, default 0 | JPA optimistic lock field |

**SlotStatus enum**:
- `AVAILABLE` — can be selected and confirmed by a patient
- `OCCUPIED` — already booked; must NOT be selectable
- `BLOCKED` — administratively blocked (doctor absent, etc.); not shown to patients

**Business rules**:
- `startDateTime` MUST be in the future at the moment of booking.
- Transitioning from `AVAILABLE` → `OCCUPIED` MUST be atomic (optimistic lock via `version`).
- `endDateTime` MUST equal `startDateTime + slotDurationMinutes` (from doctor's schedule).
- An `OCCUPIED` or `BLOCKED` slot MUST NOT be exposed as bookable to any patient.

**State transitions**:
```
AVAILABLE ──(confirm booking)──► OCCUPIED
AVAILABLE ──(admin block)──────► BLOCKED
OCCUPIED  ──(cancel appointment)► AVAILABLE  [future story]
BLOCKED   ──(admin unblock)────► AVAILABLE   [future story]
```

---

### Appointment

Represents a confirmed reservation linking a patient, a doctor, and a time slot.

| Field | Type | Constraints | Notes |
|-------|------|-------------|-------|
| id | UUID | PK, not null | |
| patientId | UUID | not null, FK → Patient | |
| doctorId | UUID | not null, FK → Doctor | Denormalized for query convenience |
| timeSlotId | UUID | not null, unique, FK → TimeSlot | One appointment per slot |
| status | AppointmentStatus | not null, default CONFIRMED | See enum |
| notificationStatus | NotificationStatus | not null, default PENDING | See enum |
| createdAt | LocalDateTime | not null | UTC |
| confirmedAt | LocalDateTime | not null | UTC; same as createdAt for v1 |

**AppointmentStatus enum**:
- `CONFIRMED` — successfully booked
- `CANCELLED` — cancelled (future story; slot reverts to AVAILABLE)

**NotificationStatus enum**:
- `PENDING` — WhatsApp send not yet attempted
- `SENT` — WhatsApp message delivered successfully
- `FAILED` — WhatsApp delivery failed; appointment remains CONFIRMED

**Business rules**:
- `timeSlotId` MUST be unique across all `CONFIRMED` appointments (enforced at DB level
  and at application level via optimistic locking).
- `notificationStatus = FAILED` MUST NOT affect `status`; the appointment stays `CONFIRMED`.
- A patient MUST NOT have more than 3 `CONFIRMED` future appointments at any time.

---

## Relationships

```
Patient ──(1)────────(N)── Appointment
Doctor  ──(1)────────(N)── TimeSlot
Doctor  ──(1)────────(N)── Appointment   (denormalized)
TimeSlot──(1)────────(0..1)─ Appointment (unique)
```

---

## Domain Events (for notification trigger)

| Event | Trigger | Consumer |
|-------|---------|----------|
| `AppointmentConfirmedEvent` | After Appointment persisted | `SendBookingConfirmationUseCase` |

The `BookAppointmentUseCase` emits `AppointmentConfirmedEvent` after persisting. The
notification use case listens and calls `NotificationGateway`. This decouples booking from
notification — a failed notification never rolls back the appointment.

---

## Port Interfaces (domain/port/)

```java
// Outbound ports — implemented in infrastructure/persistence/
interface DoctorRepository {
    List<Doctor> findAllActive();
    Optional<Doctor> findById(UUID doctorId);
}

interface TimeSlotRepository {
    List<TimeSlot> findAvailableByDoctorAndDate(UUID doctorId, LocalDate date);
    Optional<TimeSlot> findById(UUID slotId);
    TimeSlot save(TimeSlot slot);  // raises OptimisticLockException on version conflict
}

interface AppointmentRepository {
    Appointment save(Appointment appointment);
    List<Appointment> findFutureConfirmedByPatient(UUID patientId);
    Optional<Appointment> findById(UUID appointmentId);
}

interface PatientRepository {
    Optional<Patient> findByEmail(String email);
    Optional<Patient> findById(UUID patientId);
}

// Outbound port — implemented in infrastructure/notification/
interface NotificationGateway {
    NotificationResult sendBookingConfirmation(Appointment appointment, Patient patient,
                                               Doctor doctor, TimeSlot slot);
}
```
