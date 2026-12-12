package io.github.nitbravoa92.carerelay.shared;

public class CareDeskException extends RuntimeException {

    public static final String INVALID_VISIT_STATE = "INVALID_VISIT_STATE";
    public static final String INVALID_TRANSFER_STATE = "INVALID_TRANSFER_STATE";
    public static final String INVALID_INCIDENT_STATE = "INVALID_INCIDENT_STATE";
    public static final String CAREGIVER_ALREADY_BOOKED = "CAREGIVER_ALREADY_BOOKED";
    public static final String DESTINATION_NOT_CONFIRMED = "DESTINATION_NOT_CONFIRMED";

    private final String code;

    public CareDeskException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
