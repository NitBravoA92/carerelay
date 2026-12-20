package io.github.nitbravoa92.carerelay.transfer;

import io.github.nitbravoa92.carerelay.shared.Labeled;

public enum VehicleType implements Labeled {
    WHEELCHAIR("Wheelchair"),
    STRETCHER("Stretcher"),
    WITH_NURSE("With a nurse");

    private final String label;

    VehicleType(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return label;
    }
}
