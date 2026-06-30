package org.ups.citasalud.infrastructure.web.dto;

public record LoginResponse(String token, long expiresIn) {}
