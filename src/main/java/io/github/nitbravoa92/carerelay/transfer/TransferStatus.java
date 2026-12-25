package io.github.nitbravoa92.carerelay.transfer;

import io.github.nitbravoa92.carerelay.shared.Labeled;

public enum TransferStatus implements Labeled {
    REQUESTED("Requested"),
    ACCEPTED("Accepted"),
    PICKED_UP("Picked up"),
    ARRIVED("Arrived"),
    CANCELLED("Cancelled");

    private final String label;

    TransferStatus(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return label;
    }
}
