package io.github.nitbravoa92.carerelay.transfer;

import io.github.nitbravoa92.carerelay.incident.Incident;
import io.github.nitbravoa92.carerelay.shared.CareDeskException;
import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.Objects;

@Entity
@Table(name = "transfer")
@Access(AccessType.FIELD)
public class Transfer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_id", nullable = false)
    private Incident incident;

    @Column(name = "pickup_address", nullable = false, length = 300)
    private String pickupAddress;

    @Column(name = "destination_name", nullable = false, length = 200)
    private String destinationName;

    @Column(name = "destination_address", nullable = false, length = 300)
    private String destinationAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "vehicle_type", nullable = false, length = 32)
    private VehicleType vehicleType;

    @Column(name = "unit_code", length = 50)
    private String unitCode;

    @Column(name = "destination_confirmed", nullable = false)
    private boolean destinationConfirmed;

    @Enumerated(EnumType.STRING)
    @Column(name = "transfer_status", nullable = false, length = 32)
    private TransferStatus transferStatus;

    protected Transfer() {
    }

    public Transfer(Incident incident, String pickupAddress, String destinationName, String destinationAddress,
            VehicleType vehicleType) {
        this.incident = Objects.requireNonNull(incident, "incident");
        this.pickupAddress = Objects.requireNonNull(pickupAddress, "pickupAddress");
        this.destinationName = Objects.requireNonNull(destinationName, "destinationName");
        this.destinationAddress = Objects.requireNonNull(destinationAddress, "destinationAddress");
        this.vehicleType = Objects.requireNonNull(vehicleType, "vehicleType");
        this.destinationConfirmed = false;
        this.transferStatus = TransferStatus.REQUESTED;
    }

    public void acceptTransfer(String unitCode) {
        if (transferStatus != TransferStatus.REQUESTED) {
            throw new CareDeskException(CareDeskException.INVALID_TRANSFER_STATE, "Only a requested transfer can be accepted");
        }
        if (unitCode == null || unitCode.isBlank()) {
            throw new CareDeskException(CareDeskException.INVALID_TRANSFER_STATE, "Unit code is required");
        }
        incident.markInProgress();
        this.unitCode = unitCode;
        this.transferStatus = TransferStatus.ACCEPTED;
    }

    public void pickUp() {
        if (transferStatus != TransferStatus.ACCEPTED) {
            throw new CareDeskException(CareDeskException.INVALID_TRANSFER_STATE, "Only an accepted transfer can be picked up");
        }
        transferStatus = TransferStatus.PICKED_UP;
    }

    public void confirmDestination() {
        if (transferStatus == TransferStatus.CANCELLED || transferStatus == TransferStatus.ARRIVED) {
            throw new CareDeskException(CareDeskException.INVALID_TRANSFER_STATE, "Destination cannot be confirmed");
        }
        destinationConfirmed = true;
    }

    public void arrive() {
        if (transferStatus != TransferStatus.PICKED_UP) {
            throw new CareDeskException(CareDeskException.INVALID_TRANSFER_STATE, "Transfer must be picked up before arrival");
        }
        if (!isDestinationConfirmed()) {
            throw new CareDeskException(CareDeskException.DESTINATION_NOT_CONFIRMED,
                    "Destination must be confirmed before arrival");
        }
        transferStatus = TransferStatus.ARRIVED;
    }

    public void cancelOpenWork() {
        if (transferStatus == TransferStatus.ARRIVED || transferStatus == TransferStatus.CANCELLED) {
            return;
        }
        transferStatus = TransferStatus.CANCELLED;
    }

    public boolean isDestinationConfirmed() {
        return destinationConfirmed;
    }

    public String destinationConfirmationCode() {
        return destinationConfirmed ? "CONFIRMED" : "AWAITING";
    }

    public String destinationConfirmationLabel() {
        return destinationConfirmed ? "Destination confirmed" : "Awaiting destination";
    }

    public Long getId() {
        return id;
    }

    public Incident getIncident() {
        return incident;
    }

    public String getPickupAddress() {
        return pickupAddress;
    }

    public String getDestinationName() {
        return destinationName;
    }

    public String getDestinationAddress() {
        return destinationAddress;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    public String getUnitCode() {
        return unitCode;
    }

    public TransferStatus getTransferStatus() {
        return transferStatus;
    }
}
