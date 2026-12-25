package io.github.nitbravoa92.carerelay.web;

import io.github.nitbravoa92.carerelay.transfer.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TransferRequest(
        @NotBlank @Size(max = 300) String pickupAddress,
        @NotBlank @Size(max = 200) String destinationName,
        @NotBlank @Size(max = 300) String destinationAddress,
        @NotNull VehicleType vehicleType) {
}
