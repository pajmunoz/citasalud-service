package org.ups.citasalud.infrastructure.web.dto;

import java.util.UUID;

public record DoctorResponse(UUID id, String fullName, String specialty, String location) {}
