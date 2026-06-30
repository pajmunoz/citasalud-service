# Quickstart Validation Guide: Reserva de Cita en Línea 24/7

**Feature**: 001-reserva-cita-online
**Date**: 2026-06-29

This guide describes how to validate the feature end-to-end after implementation.
It is **not** an implementation guide — see `data-model.md` and `contracts/citasalud-api.yml`
for design details, and `tasks.md` for implementation steps.

---

## Prerequisites

| Requirement | Value |
|-------------|-------|
| Java | 25 |
| Gradle | Wrapper included (`./gradlew`) |
| Runtime DB | H2 in-memory (auto-configured via `schema.sql` + `data.sql`; no manual setup) |
| WhatsApp API | Mock adapter active in `test` profile (`FakeNotificationGateway`) |
| Port | 8080 (default Spring Boot) |

### Seeded Data (loaded automatically from `data.sql`)

| Resource | Value |
|----------|-------|
| **Patient email** | `paciente@citasalud.co` |
| **Patient password** | `Test1234!` |
| **Patient WhatsApp** | `+573001234567` |
| **Doctors** | ≥ 3 active (Medicina General, Pediatría, Cardiología) |
| **Time slots** | Next 30 days, 08:00–17:00, 30-min intervals per doctor |

> These credentials are for **dev and functional test use only**. The seeded patient
> is the account used by `BookAppointmentFunctionalTest` — do not delete it from `data.sql`.

---

## Step 1 · Build and Run All Tests

```bash
# From project root — runs unit, integration, and functional tests + JaCoCo report
./gradlew clean test jacocoTestReport jacocoTestCoverageVerification

# Expected outcome:
# BUILD SUCCESSFUL
# JaCoCo: per-class coverage > 80%, global ≥ 80%
# Report: build/reports/jacoco/test/html/index.html
```

---

## Step 2 · Start the Application (manual flow validation)

```bash
./gradlew bootRun
# Application starts on http://localhost:8080
```

---

## Step 3 · Validate US-01 Happy Path (Book Available Appointment)

Run the following `curl` commands in sequence against the running application.

### 3a. Authenticate as patient

```bash
curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"paciente@citasalud.co","password":"Test1234!"}' | jq .
```

**Expected**: HTTP 200 with `{"token": "...", "expiresIn": 28800}`

Save the token:
```bash
TOKEN="<paste token here>"
```

### 3b. List available doctors

```bash
curl -s http://localhost:8080/api/v1/doctors \
  -H "Authorization: Bearer $TOKEN" | jq .
```

**Expected**: HTTP 200 — array containing at least one doctor with `id`, `fullName`, `specialty`.

Save a doctor ID:
```bash
DOCTOR_ID="<paste doctorId here>"
```

### 3c. List available slots for tomorrow

```bash
TOMORROW=$(date -v+1d +%Y-%m-%d 2>/dev/null || date -d "+1 day" +%Y-%m-%d)
curl -s "http://localhost:8080/api/v1/doctors/$DOCTOR_ID/slots?date=$TOMORROW" \
  -H "Authorization: Bearer $TOKEN" | jq .
```

**Expected**: HTTP 200 — array of slots with `status: "AVAILABLE"`.

Save an available slot ID:
```bash
SLOT_ID="<paste slotId here>"
```

### 3d. Book the appointment

```bash
curl -s -X POST http://localhost:8080/api/v1/appointments \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"timeSlotId\":\"$SLOT_ID\"}" | jq .
```

**Expected**: HTTP 201 with appointment object:
- `status: "CONFIRMED"`
- `notificationStatus: "SENT"` (or `"FAILED"` if WhatsApp mock is configured to fail)
- `timeSlot.status: "OCCUPIED"`

### 3e. Verify slot is now occupied

```bash
curl -s "http://localhost:8080/api/v1/doctors/$DOCTOR_ID/slots?date=$TOMORROW" \
  -H "Authorization: Bearer $TOKEN" | jq ".[] | select(.id == \"$SLOT_ID\")"
```

**Expected**: The slot appears with `status: "OCCUPIED"`.

---

## Step 4 · Validate US-02 (Unavailable Slot — Double-Booking Prevention)

Using the same `SLOT_ID` from Step 3 (now OCCUPIED), attempt to book it again.

```bash
curl -s -X POST http://localhost:8080/api/v1/appointments \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d "{\"timeSlotId\":\"$SLOT_ID\"}" | jq .
```

**Expected**: HTTP 409 with:
```json
{
  "code": "SLOT_NOT_AVAILABLE",
  "message": "El turno seleccionado ya no está disponible. Por favor elige otro horario.",
  "timestamp": "..."
}
```

---

## Step 5 · Validate US-03 (WhatsApp Confirmation)

In tests, the `NotificationGateway` is replaced by a `FakeNotificationGateway` that records
calls. Check functional test assertions that verify:

1. `FakeNotificationGateway.getSentNotifications()` contains one entry after a successful booking.
2. The notification payload includes `doctorName`, `appointmentDate`, `appointmentTime`.
3. When the fake is configured to fail, `appointment.notificationStatus == FAILED` and the
   appointment remains `CONFIRMED`.

See `src/test/java/.../functional/BookAppointmentFunctionalTest.java` for the full BDD scenario.

---

## Step 6 · Validate API Contract

```bash
# Ensure the OpenAPI spec is valid (requires swagger-cli or spectral)
npx @stoplight/spectral-cli lint specs/001-reserva-cita-online/contracts/citasalud-api.yml

# Or using openapi-generator's validate goal:
./gradlew openApiValidate
```

**Expected**: No validation errors.

---

## Step 7 · Check Coverage Report

After running Step 1, open:

```
build/reports/jacoco/test/html/index.html
```

Verify:
- Total instruction coverage ≥ 80%
- No class in `org.ups.citasalud.domain` or `org.ups.citasalud.infrastructure` below 80%
- `build/generated/` classes are excluded from the report

---

## Acceptance Sign-off Checklist

| Scenario | Expected Result | Pass? |
|----------|-----------------|-------|
| Patient books available slot | HTTP 201, slot OCCUPIED, WhatsApp sent | |
| Second patient books same slot | HTTP 409, slot still OCCUPIED | |
| WhatsApp fails | HTTP 201, notificationStatus=FAILED, appointment CONFIRMED | |
| Unauthenticated request | HTTP 401 | |
| Request for past date | HTTP 400 | |
| Patient exceeds 3 appointment limit | HTTP 422 | |
| All tests pass | BUILD SUCCESSFUL | |
| JaCoCo thresholds met | BUILD SUCCESSFUL (no threshold failure) | |
