package io.github.nitbravoa92.carerelay.incident;

import io.github.nitbravoa92.carerelay.shared.CareDeskException;
import io.github.nitbravoa92.carerelay.shared.DeskFixtures;
import io.github.nitbravoa92.carerelay.transfer.Transfer;
import io.github.nitbravoa92.carerelay.transfer.TransferStatus;
import io.github.nitbravoa92.carerelay.transfer.VehicleType;
import io.github.nitbravoa92.carerelay.visit.HomeVisit;
import io.github.nitbravoa92.carerelay.visit.VisitStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IncidentRulesTest {

    @Test
    void closeRequiresEveryChildFinishedAndOneCompletedPath() {
        Incident incident = DeskFixtures.openIncident();
        HomeVisit completedVisit = incident.scheduleVisit(at(9), at(10));
        completedVisit.assignCaregiver("caregiver", List.of());
        completedVisit.depart();
        completedVisit.completeVisit();
        HomeVisit openVisit = incident.scheduleVisit(at(11), at(12));

        CareDeskException stillOpen = assertThrows(CareDeskException.class, incident::closeIncident);
        assertThat(stillOpen.getCode()).isEqualTo(CareDeskException.INVALID_INCIDENT_STATE);

        openVisit.cancelVisit();
        incident.closeIncident();

        assertThat(incident.getIncidentStatus()).isEqualTo(IncidentStatus.CLOSED);
    }

    @Test
    void cancelledWorkAloneCannotCloseAnIncident() {
        Incident incident = DeskFixtures.openIncident();
        HomeVisit homeVisit = incident.scheduleVisit(at(9), at(10));
        homeVisit.assignCaregiver("caregiver", List.of());
        homeVisit.cancelVisit();

        CareDeskException exception = assertThrows(CareDeskException.class, incident::closeIncident);

        assertThat(exception.getCode()).isEqualTo(CareDeskException.INVALID_INCIDENT_STATE);
        assertThat(incident.getIncidentStatus()).isEqualTo(IncidentStatus.IN_PROGRESS);
    }

    @Test
    void arrivedTransferIsEnoughToClose() {
        Incident incident = DeskFixtures.openIncident();
        Transfer transfer = incident.requestTransfer("10 Oak Street", "Day Clinic", "20 Pine Street", VehicleType.WITH_NURSE);
        transfer.acceptTransfer("UNIT-2");
        transfer.confirmDestination();
        transfer.pickUp();
        transfer.arrive();

        incident.closeIncident();

        assertThat(incident.getIncidentStatus()).isEqualTo(IncidentStatus.CLOSED);
    }

    @Test
    void cancelIncidentStopsOpenChildrenAndKeepsFinishedWork() {
        Incident incident = DeskFixtures.openIncident();
        HomeVisit completedVisit = incident.scheduleVisit(at(8), at(9));
        completedVisit.assignCaregiver("caregiver", List.of());
        completedVisit.depart();
        completedVisit.completeVisit();
        HomeVisit enRouteVisit = incident.scheduleVisit(at(10), at(11));
        enRouteVisit.assignCaregiver("caregiver", List.of());
        enRouteVisit.depart();
        Transfer arrivedTransfer = incident.requestTransfer("10 Oak Street", "Day Clinic", "20 Pine Street", VehicleType.WHEELCHAIR);
        arrivedTransfer.acceptTransfer("UNIT-1");
        arrivedTransfer.confirmDestination();
        arrivedTransfer.pickUp();
        arrivedTransfer.arrive();
        Transfer pickedUpTransfer = incident.requestTransfer("10 Oak Street", "Imaging", "30 Pine Street", VehicleType.STRETCHER);
        pickedUpTransfer.acceptTransfer("UNIT-2");
        pickedUpTransfer.pickUp();

        incident.cancelIncident();

        assertThat(incident.getIncidentStatus()).isEqualTo(IncidentStatus.CANCELLED);
        assertThat(completedVisit.getVisitStatus()).isEqualTo(VisitStatus.COMPLETED);
        assertThat(enRouteVisit.getVisitStatus()).isEqualTo(VisitStatus.CANCELLED);
        assertThat(arrivedTransfer.getTransferStatus()).isEqualTo(TransferStatus.ARRIVED);
        assertThat(pickedUpTransfer.getTransferStatus()).isEqualTo(TransferStatus.CANCELLED);
    }

    @Test
    void closedIncidentCannotBeCancelled() {
        Incident incident = DeskFixtures.openIncident();
        Transfer transfer = incident.requestTransfer("10 Oak Street", "Day Clinic", "20 Pine Street", VehicleType.WHEELCHAIR);
        transfer.acceptTransfer("UNIT-1");
        transfer.confirmDestination();
        transfer.pickUp();
        transfer.arrive();
        incident.closeIncident();

        CareDeskException exception = assertThrows(CareDeskException.class, incident::cancelIncident);

        assertThat(exception.getCode()).isEqualTo(CareDeskException.INVALID_INCIDENT_STATE);
        assertThat(incident.getIncidentStatus()).isEqualTo(IncidentStatus.CLOSED);
    }

    private static LocalDateTime at(int hour) {
        return LocalDateTime.of(2026, 12, 12, hour, 0);
    }
}
