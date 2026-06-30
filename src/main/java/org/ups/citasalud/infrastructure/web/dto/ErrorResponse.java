package org.ups.citasalud.infrastructure.web.dto;

import java.time.LocalDateTime;

public record ErrorResponse(String code, String message, LocalDateTime timestamp) {}
