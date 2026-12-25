package io.github.nitbravoa92.carerelay.security;

import io.github.nitbravoa92.carerelay.shared.Labeled;

import java.util.Arrays;

public enum DeskRole implements Labeled {
    COORDINATOR("Coordinator"),
    CAREGIVER("Caregiver"),
    DISPATCHER("Dispatcher");

    private final String label;

    DeskRole(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return label;
    }

    public static String labelFor(String code) {
        return Arrays.stream(values())
                .filter(role -> role.name().equals(code))
                .map(DeskRole::label)
                .findFirst()
                .orElse("Signed in");
    }
}
