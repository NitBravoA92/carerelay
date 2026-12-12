package io.github.nitbravoa92.carerelay.visit;

import io.github.nitbravoa92.carerelay.incident.Incident;
import io.github.nitbravoa92.carerelay.incident.IncidentStatus;
import io.github.nitbravoa92.carerelay.shared.CareDeskException;
import io.github.nitbravoa92.carerelay.shared.DeskFixtures;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HomeVisitRulesTest {

    @Test
    void overlappingWindowsAreDetected() {
        Incident incident = DeskFixtures.openIncident();
        HomeVisit morningVisit = incident.scheduleVisit(at(10), at(12));
        HomeVisit crossingVisit = incident.scheduleVisit(at(11), at(13));
        HomeVisit laterVisit = incident.scheduleVisit(at(12), at(14));

        assertThat(morningVisit.hasOverlappingWindow(crossingVisit)).isTrue();
        assertThat(morningVisit.hasOverlappingWindow(laterVisit)).isFalse();
    }

    @Test
    void assigningAnOverlappingActiveVisitIsRejected() {
        Incident incident = DeskFixtures.openIncident();
        HomeVisit bookedVisit = incident.scheduleVisit(at(10), at(12));
        bookedVisit.assignCaregiver("caregiver", List.of());
        bookedVisit.depart();
        HomeVisit overlappingVisit = incident.scheduleVisit(at(11), at(13));

        CareDeskException exception = assertThrows(CareDeskException.class,
                () -> overlappingVisit.assignCaregiver("caregiver", List.of(bookedVisit)));

        assertThat(exception.getCode()).isEqualTo(CareDeskException.CAREGIVER_ALREADY_BOOKED);
        assertThat(overlappingVisit.getVisitStatus()).isEqualTo(VisitStatus.REQUESTED);
        assertThat(overlappingVisit.getCaregiverUsername()).isNull();
    }

    @Test
    void completedAndTouchingVisitsDoNotBlockAssignment() {
        Incident incident = DeskFixtures.openIncident();
        HomeVisit finishedVisit = incident.scheduleVisit(at(8), at(10));
        finishedVisit.assignCaregiver("caregiver", List.of());
        finishedVisit.depart();
        finishedVisit.completeVisit();
        HomeVisit touchingVisit = incident.scheduleVisit(at(10), at(12));

        touchingVisit.assignCaregiver("caregiver", List.of(finishedVisit));

        assertThat(touchingVisit.getVisitStatus()).isEqualTo(VisitStatus.ASSIGNED);
        assertThat(touchingVisit.getCaregiverUsername()).isEqualTo("caregiver");
        assertThat(incident.getIncidentStatus()).isEqualTo(IncidentStatus.IN_PROGRESS);
    }

    @Test
    void illegalVisitTransitionsAreRejected() {
        Incident incident = DeskFixtures.openIncident();
        HomeVisit homeVisit = incident.scheduleVisit(at(10), at(12));

        CareDeskException departTooEarly = assertThrows(CareDeskException.class, homeVisit::depart);
        assertThat(departTooEarly.getCode()).isEqualTo(CareDeskException.INVALID_VISIT_STATE);

        homeVisit.assignCaregiver("caregiver", List.of());
        CareDeskException completeTooEarly = assertThrows(CareDeskException.class, homeVisit::completeVisit);
        assertThat(completeTooEarly.getCode()).isEqualTo(CareDeskException.INVALID_VISIT_STATE);

        homeVisit.depart();
        CareDeskException cancelTooLate = assertThrows(CareDeskException.class, homeVisit::cancelVisit);
        assertThat(cancelTooLate.getCode()).isEqualTo(CareDeskException.INVALID_VISIT_STATE);
        assertThat(homeVisit.getVisitStatus()).isEqualTo(VisitStatus.EN_ROUTE);
    }

    @Test
    void requestedAndAssignedVisitsCanBeCancelled() {
        Incident incident = DeskFixtures.openIncident();
        HomeVisit requestedVisit = incident.scheduleVisit(at(10), at(11));
        HomeVisit assignedVisit = incident.scheduleVisit(at(12), at(13));
        assignedVisit.assignCaregiver("caregiver", List.of());

        requestedVisit.cancelVisit();
        assignedVisit.cancelVisit();

        assertThat(requestedVisit.getVisitStatus()).isEqualTo(VisitStatus.CANCELLED);
        assertThat(assignedVisit.getVisitStatus()).isEqualTo(VisitStatus.CANCELLED);
    }

    private static LocalDateTime at(int hour) {
        return LocalDateTime.of(2026, 12, 12, hour, 0);
    }
}
