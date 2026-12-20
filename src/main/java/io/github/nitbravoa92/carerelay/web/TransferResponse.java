package io.github.nitbravoa92.carerelay.web;

import io.github.nitbravoa92.carerelay.transfer.TransferStatus;
import io.github.nitbravoa92.carerelay.transfer.VehicleType;

public record TransferResponse(
        Long transferId,
        Long incidentId,
        String pickupAddress,
        String destinationName,
        String destinationAddress,
        VehicleType vehicleType,
        String vehicleTypeLabel,
        String unitCode,
        boolean destinationConfirmed,
        String destinationConfirmationCode,
        String destinationConfirmationLabel,
        TransferStatus transferStatus,
        String transferStatusLabel) {
}
