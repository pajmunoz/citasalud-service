package org.ups.citasalud.domain.model;

public class SlotNotAvailableException extends RuntimeException {

    public SlotNotAvailableException() {
        super("El turno seleccionado ya no está disponible. Por favor elige otro horario.");
    }

    public SlotNotAvailableException(String message) {
        super(message);
    }
}
