package io.github.nitbravoa92.carerelay.visit;

import io.github.nitbravoa92.carerelay.shared.Labeled;

public enum VisitStatus implements Labeled {
    REQUESTED("Requested"),
    ASSIGNED("Assigned"),
    EN_ROUTE("En route"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled");

    private final String label;

    VisitStatus(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return label;
    }
}
