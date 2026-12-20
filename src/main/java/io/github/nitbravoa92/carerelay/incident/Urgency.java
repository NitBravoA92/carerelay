package io.github.nitbravoa92.carerelay.incident;

import io.github.nitbravoa92.carerelay.shared.Labeled;

public enum Urgency implements Labeled {
    ROUTINE("Routine"),
    SAME_DAY("Same day"),
    URGENT("Urgent");

    private final String label;

    Urgency(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return label;
    }
}
