# Feature Specification: Reserva de Cita en Línea 24/7

**Feature Branch**: `001-reserva-cita-online`

**Epic**: E-01 · Story Points: 8

**Created**: 2026-06-29

**Status**: Draft

**Input**: US-01 — Como paciente, quiero reservar una cita en línea en cualquier momento del día,
para no tener que llamar durante mi horario de almuerzo ni acumular intentos fallidos.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Book an Available Appointment (Priority: P1)

A registered patient accesses the booking system at any hour of the day or night, selects a
doctor, browses available time slots for a chosen date, and confirms a reservation. The system
records the appointment immediately and locks the time slot to prevent any other patient from
booking it simultaneously.

**Why this priority**: This is the core value of the feature — the entire epic fails if a patient
cannot successfully complete a booking. All other user stories depend on this flow existing first.

**Independent Test**: A patient with a registered account can browse to the booking section, pick
a doctor and an open slot, confirm, and see their new appointment listed under "Mis citas".

**Acceptance Scenarios**:

1. **Given** a registered patient is logged in and the booking system is accessible at 11 PM,
   **When** the patient selects a doctor, a future date, and an available time slot and confirms,
   **Then** the appointment is saved, the slot is marked occupied, and the patient sees a
   success confirmation on screen.

2. **Given** two patients attempt to book the same last available slot at the same moment,
   **When** both submit the confirmation simultaneously,
   **Then** only the first confirmation succeeds; the second patient receives a message that
   the slot is no longer available and is prompted to choose another.

---

### User Story 2 - Unavailable Slot Handling (Priority: P2)

When a patient selects or attempts to confirm a time slot that is already occupied, the system
clearly communicates the unavailability and guides the patient to choose a different open slot
without losing their doctor or date selection.

**Why this priority**: Preventing double-booking and providing a clear recovery path are essential
for user trust; a confusing error here directly causes the patient to abandon the booking.

**Independent Test**: Can be tested independently by pre-booking a slot and then having a second
patient attempt to book the same slot — the system must block it and display guidance.

**Acceptance Scenarios**:

1. **Given** a patient has selected a time slot that was occupied between the moment of
   viewing and the moment of confirmation,
   **When** the patient presses confirm,
   **Then** the system displays the slot as unavailable (visually distinct, e.g., greyed out),
   does not register an appointment, and shows a message inviting the patient to select
   another available slot.

2. **Given** a patient is browsing the calendar and a slot becomes occupied in real time
   (another patient books it),
   **When** the patient views that slot,
   **Then** the slot is displayed as unavailable before any confirmation attempt.

---

### User Story 3 - WhatsApp Booking Confirmation (Priority: P3)

After a patient successfully confirms an appointment, the system automatically sends a
WhatsApp message to the patient's registered phone number containing the appointment details
(doctor name, date, time, and location or meeting link).

**Why this priority**: The WhatsApp confirmation is the primary post-booking touchpoint stated
in the user story. It reduces no-shows and eliminates the need for the patient to screenshot
or memorize their appointment details.

**Independent Test**: After completing a booking (US1 happy path), the patient's WhatsApp
number receives a message within 2 minutes containing all appointment details.

**Acceptance Scenarios**:

1. **Given** a patient has just confirmed a new appointment,
   **When** the confirmation is processed,
   **Then** a WhatsApp message is sent to the patient's registered phone number within
   2 minutes, containing the doctor's name, appointment date and time, and any
   location or care-mode details.

2. **Given** the WhatsApp delivery fails (e.g., invalid number or service unavailability),
   **When** the notification attempt times out or errors,
   **Then** the appointment remains confirmed and saved; the patient is informed on-screen
   that the WhatsApp confirmation could not be delivered and is shown the appointment
   details directly in the UI.

---

### Edge Cases

- What happens when a patient attempts to book a time slot in the past (e.g., a date that
  just passed due to a clock discrepancy)?
- How does the system handle a patient who has no WhatsApp-registered number on file?
- What if a doctor cancels or removes availability after a patient has already booked that slot?
- What happens when the patient closes the browser after the slot is reserved but before
  they receive the on-screen confirmation?
- How many open appointments can a single patient hold simultaneously?

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: System MUST allow a logged-in patient to browse the list of available doctors.
- **FR-002**: System MUST allow a patient to select a doctor and view their available time
  slots for a chosen date.
- **FR-003**: System MUST allow a patient to select an available time slot and confirm a
  booking.
- **FR-004**: System MUST register the appointment and mark the selected time slot as occupied
  immediately upon confirmation.
- **FR-005**: System MUST prevent any other patient from booking a slot that is already
  occupied; occupied slots MUST be visually distinguishable from available ones.
- **FR-006**: System MUST display a clear, actionable message when a patient attempts to
  confirm an unavailable slot, and MUST invite the patient to select an alternative.
- **FR-007**: System MUST send a WhatsApp notification to the patient's registered phone
  number upon successful appointment confirmation, containing: doctor full name, appointment
  date and time, and doctor's consulting location (e.g., "Consultorio 301 — Sede Norte").
- **FR-008**: System MUST handle WhatsApp delivery failures gracefully — the appointment
  MUST remain confirmed regardless of notification outcome.
- **FR-009**: System MUST be available for appointment booking 24 hours a day, 7 days a week
  with no scheduled downtime windows. *(Verifiable at the application layer via a liveness/
  readiness health probe — `GET /actuator/health` MUST be reachable without authentication and
  report `UP`, enabling external orchestration to guarantee 24/7 uptime. Covered by
  `SystemAvailabilityFunctionalTest`. Infrastructure-level uptime SLAs remain an operational
  concern outside automated verification.)*
- **FR-010**: System MUST require patient authentication before allowing any booking action.

### Key Entities

- **Patient**: The person requesting a medical appointment. Has a registered account with
  contact information including a WhatsApp-registered phone number.
- **Doctor**: The healthcare professional with whom the appointment is requested. Has a name,
  specialty, and a defined weekly schedule.
- **Time Slot**: A specific date-and-time block within a doctor's schedule. States: available
  or occupied. Duration is fixed per doctor or specialty.
- **Appointment**: A confirmed reservation that links a patient, a doctor, and a time slot.
  Carries confirmation status, creation timestamp, and notification delivery status.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A patient can complete the full booking flow (select doctor → select slot →
  confirm) in under 3 minutes from start to confirmation screen.
- **SC-002**: The booking system is available 24/7; no scheduled maintenance window prevents
  patients from booking.
- **SC-003**: 100% of successfully confirmed appointments result in zero double-bookings; no
  two patients can hold a reservation for the same doctor and time slot.
- **SC-004**: WhatsApp confirmation messages are delivered within 2 minutes of a successful
  booking for at least 95% of confirmations.
- **SC-005**: When a slot becomes unavailable, the system surfaces the unavailability to the
  patient before or at confirmation — never after a false successful confirmation.
- **SC-006**: 90% of patients successfully complete their first booking attempt without
  requiring support assistance.

## Assumptions

- Patients have a registered account in the system; anonymous/guest booking is out of scope
  for this story.
- Each patient has a WhatsApp-registered phone number stored in their profile at registration
  time.
- The doctor catalog and their weekly schedules are managed through a separate administrative
  feature (out of scope); this feature consumes the catalog as read-only data.
- Time slots have a fixed, pre-configured duration (e.g., 20 or 30 minutes) defined per
  doctor or specialty; slot duration selection is out of scope.
- The system operates in Colombia local time (America/Bogota, UTC-5); no multi-timezone
  support required for v1.
- A patient may not hold more than 3 future unconfirmed or pending appointments simultaneously
  (industry standard to prevent slot hoarding); exact limit may be adjusted at planning stage.
- The "outside phone service hours" context from the user story implies 24/7 availability is
  the key differentiator versus the existing telephone channel; no system-level booking hours
  restriction is applied.
