-- Seed doctors (read-only reference data for this feature)
MERGE INTO doctors (id, full_name, specialty, location, active)
KEY (id)
VALUES
    ('d1000000-0000-0000-0000-000000000001',
     'Dra. María López',
     'Medicina General',
     'Consultorio 301 — Sede Norte, Calle 100 #15-20, Bogotá',
     TRUE),
    ('d1000000-0000-0000-0000-000000000002',
     'Dr. Carlos Rivas',
     'Pediatría',
     'Consultorio 205 — Sede Sur, Carrera 7 #32-10, Bogotá',
     TRUE),
    ('d1000000-0000-0000-0000-000000000003',
     'Dra. Ana Morales',
     'Cardiología',
     'Consultorio 410 — Torre Médica, Av. El Dorado #68-11, Bogotá',
     TRUE);
