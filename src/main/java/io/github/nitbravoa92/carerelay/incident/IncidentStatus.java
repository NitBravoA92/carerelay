package io.github.nitbravoa92.carerelay.incident;

import io.github.nitbravoa92.carerelay.shared.Labeled;

public enum IncidentStatus implements Labeled {
    OPEN("Open"),
    IN_PROGRESS("In progress"),
    CLOSED("Closed"),
    CANCELLED("Cancelled");

    private final String label;

    IncidentStatus(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return label;
    }
}
