package io.github.nitbravoa92.carerelay.transfer;

import io.github.nitbravoa92.carerelay.incident.Incident;
import io.github.nitbravoa92.carerelay.incident.IncidentStatus;
import io.github.nitbravoa92.carerelay.shared.CareDeskException;
import io.github.nitbravoa92.carerelay.shared.DeskFixtures;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TransferRulesTest {

    @Test
    void arrivalWithoutConfirmationIsRejected() {
        Transfer transfer = requestedTransfer();
        transfer.acceptTransfer("UNIT-7");
        transfer.pickUp();

        CareDeskException exception = assertThrows(CareDeskException.class, transfer::arrive);

        assertThat(exception.getCode()).isEqualTo(CareDeskException.DESTINATION_NOT_CONFIRMED);
        assertThat(transfer.isDestinationConfirmed()).isFalse();
        assertThat(transfer.getTransferStatus()).isEqualTo(TransferStatus.PICKED_UP);
    }

    @Test
    void illegalTransferTransitionsAreRejected() {
        Transfer transfer = requestedTransfer();

        CareDeskException pickupTooEarly = assertThrows(CareDeskException.class, transfer::pickUp);
        assertThat(pickupTooEarly.getCode()).isEqualTo(CareDeskException.INVALID_TRANSFER_STATE);

        transfer.acceptTransfer("UNIT-7");
        CareDeskException secondAccept = assertThrows(CareDeskException.class, () -> transfer.acceptTransfer("UNIT-8"));
        assertThat(secondAccept.getCode()).isEqualTo(CareDeskException.INVALID_TRANSFER_STATE);

        CareDeskException arriveTooEarly = assertThrows(CareDeskException.class, transfer::arrive);
        assertThat(arriveTooEarly.getCode()).isEqualTo(CareDeskException.INVALID_TRANSFER_STATE);
        assertThat(transfer.getTransferStatus()).isEqualTo(TransferStatus.ACCEPTED);
        assertThat(transfer.getUnitCode()).isEqualTo("UNIT-7");
    }

    @Test
    void confirmedTransferCanArriveAndOpensTheIncident() {
        Incident incident = DeskFixtures.openIncident();
        Transfer transfer = incident.requestTransfer("10 Oak Street", "Day Clinic", "20 Pine Street", VehicleType.WHEELCHAIR);

        transfer.acceptTransfer("UNIT-7");
        transfer.confirmDestination();
        transfer.pickUp();
        transfer.arrive();

        assertThat(transfer.isDestinationConfirmed()).isTrue();
        assertThat(transfer.getTransferStatus()).isEqualTo(TransferStatus.ARRIVED);
        assertThat(incident.getIncidentStatus()).isEqualTo(IncidentStatus.IN_PROGRESS);
    }

    private static Transfer requestedTransfer() {
        return DeskFixtures.openIncident().requestTransfer("10 Oak Street", "Day Clinic", "20 Pine Street", VehicleType.STRETCHER);
    }
}
