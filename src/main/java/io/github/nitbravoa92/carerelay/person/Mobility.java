package io.github.nitbravoa92.carerelay.person;

import io.github.nitbravoa92.carerelay.shared.Labeled;

public enum Mobility implements Labeled {
    WALKING("Walking"),
    WHEELCHAIR("Wheelchair"),
    STRETCHER("Stretcher");

    private final String label;

    Mobility(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return label;
    }
}
