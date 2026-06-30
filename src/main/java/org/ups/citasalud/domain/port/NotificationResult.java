package org.ups.citasalud.domain.port;

public class NotificationResult {

    private final boolean success;
    private final String errorMessage;

    private NotificationResult(boolean success, String errorMessage) {
        this.success = success;
        this.errorMessage = errorMessage;
    }

    public static NotificationResult sent() {
        return new NotificationResult(true, null);
    }

    public static NotificationResult failed(String errorMessage) {
        return new NotificationResult(false, errorMessage);
    }

    public boolean isSuccess() { return success; }
    public String getErrorMessage() { return errorMessage; }
}
