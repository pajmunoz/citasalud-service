package org.ups.citasalud.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record BookAppointmentRequest(@NotNull UUID timeSlotId) {}
