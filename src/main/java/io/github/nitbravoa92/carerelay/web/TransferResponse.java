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
        String unitCode,
        boolean destinationConfirmed,
        TransferStatus transferStatus) {
}
