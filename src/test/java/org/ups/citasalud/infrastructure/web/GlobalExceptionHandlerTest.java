package org.ups.citasalud.infrastructure.web;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.ups.citasalud.domain.model.PatientAppointmentLimitException;
import org.ups.citasalud.domain.model.SlotNotAvailableException;
import org.ups.citasalud.infrastructure.web.dto.ErrorResponse;

import java.util.List;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("GlobalExceptionHandler")
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    @DisplayName("SlotNotAvailableException returns 409 CONFLICT with SLOT_NOT_AVAILABLE code")
    void handleSlotNotAvailable_returns409() {
        ResponseEntity<ErrorResponse> response =
                handler.handleSlotNotAvailable(new SlotNotAvailableException("slot taken"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().code()).isEqualTo("SLOT_NOT_AVAILABLE");
        assertThat(response.getBody().message()).isEqualTo("slot taken");
    }

    @Test
    @DisplayName("PatientAppointmentLimitException returns 422 with APPOINTMENT_LIMIT_REACHED code")
    void handleAppointmentLimit_returns422() {
        ResponseEntity<ErrorResponse> response =
                handler.handleAppointmentLimit(new PatientAppointmentLimitException());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().code()).isEqualTo("APPOINTMENT_LIMIT_REACHED");
    }

    @Test
    @DisplayName("NoSuchElementException returns 404 NOT_FOUND")
    void handleNotFound_returns404() {
        ResponseEntity<ErrorResponse> response =
                handler.handleNotFound(new NoSuchElementException("not found"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().code()).isEqualTo("NOT_FOUND");
    }

    @Test
    @DisplayName("SecurityException returns 403 FORBIDDEN")
    void handleForbidden_returns403() {
        ResponseEntity<ErrorResponse> response =
                handler.handleForbidden(new SecurityException("access denied"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().code()).isEqualTo("FORBIDDEN");
    }

    @Test
    @DisplayName("BadCredentialsException returns 401 UNAUTHORIZED")
    void handleUnauthorized_badCredentials_returns401() {
        ResponseEntity<ErrorResponse> response =
                handler.handleUnauthorized(new BadCredentialsException("bad creds"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().code()).isEqualTo("INVALID_CREDENTIALS");
    }

    @Test
    @DisplayName("UsernameNotFoundException returns 401 UNAUTHORIZED")
    void handleUnauthorized_usernameNotFound_returns401() {
        ResponseEntity<ErrorResponse> response =
                handler.handleUnauthorized(new UsernameNotFoundException("user not found"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().code()).isEqualTo("INVALID_CREDENTIALS");
    }

    @Test
    @DisplayName("IllegalArgumentException returns 400 BAD_REQUEST")
    void handleBadRequest_returns400() {
        ResponseEntity<ErrorResponse> response =
                handler.handleBadRequest(new IllegalArgumentException("invalid input"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().code()).isEqualTo("BAD_REQUEST");
        assertThat(response.getBody().message()).isEqualTo("invalid input");
    }

    @Test
    @DisplayName("MethodArgumentNotValidException returns 400 VALIDATION_ERROR")
    void handleValidation_returns400() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(
                List.of(new FieldError("request", "timeSlotId", "must not be null")));

        ResponseEntity<ErrorResponse> response = handler.handleValidation(ex);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().code()).isEqualTo("VALIDATION_ERROR");
        assertThat(response.getBody().message()).contains("timeSlotId");
    }

    @Test
    @DisplayName("Generic Exception returns 500 INTERNAL_SERVER_ERROR")
    void handleGeneric_returns500() {
        ResponseEntity<ErrorResponse> response =
                handler.handleGeneric(new RuntimeException("unexpected"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().code()).isEqualTo("INTERNAL_ERROR");
    }
}
