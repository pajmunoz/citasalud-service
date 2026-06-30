package org.ups.citasalud.infrastructure.web.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record TimeSlotResponse(UUID id, LocalDateTime startDateTime, LocalDateTime endDateTime,
                                String status) {}
