package io.github.nitbravoa92.carerelay.incident;

import io.github.nitbravoa92.carerelay.person.Person;
import io.github.nitbravoa92.carerelay.shared.CareDeskException;
import io.github.nitbravoa92.carerelay.transfer.Transfer;
import io.github.nitbravoa92.carerelay.transfer.TransferStatus;
import io.github.nitbravoa92.carerelay.transfer.VehicleType;
import io.github.nitbravoa92.carerelay.visit.HomeVisit;
import io.github.nitbravoa92.carerelay.visit.VisitStatus;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "incident")
@Access(AccessType.FIELD)
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "person_id", nullable = false)
    private Person person;

    @Enumerated(EnumType.STRING)
    @Column(name = "urgency", nullable = false, length = 32)
    private Urgency urgency;

    @Column(name = "summary", nullable = false, length = 500)
    private String summary;

    @Column(name = "opened_by_username", nullable = false, length = 100)
    private String openedByUsername;

    @Enumerated(EnumType.STRING)
    @Column(name = "incident_status", nullable = false, length = 32)
    private IncidentStatus incidentStatus;

    @OneToMany(mappedBy = "incident")
    @OrderBy("id ASC")
    private List<HomeVisit> visits = new ArrayList<>();

    @OneToMany(mappedBy = "incident")
    @OrderBy("id ASC")
    private List<Transfer> transfers = new ArrayList<>();

    protected Incident() {
    }

    public Incident(Person person, Urgency urgency, String summary, String openedByUsername) {
        this.person = Objects.requireNonNull(person, "person");
        this.urgency = Objects.requireNonNull(urgency, "urgency");
        this.summary = Objects.requireNonNull(summary, "summary");
        this.openedByUsername = Objects.requireNonNull(openedByUsername, "openedByUsername");
        this.incidentStatus = IncidentStatus.OPEN;
    }

    public HomeVisit scheduleVisit(LocalDateTime windowStart, LocalDateTime windowEnd) {
        ensureAcceptingWork();
        if (windowStart == null || windowEnd == null || !windowEnd.isAfter(windowStart)) {
            throw new CareDeskException(CareDeskException.INVALID_VISIT_STATE, "Visit window must end after it starts");
        }
        HomeVisit homeVisit = new HomeVisit(this, windowStart, windowEnd);
        visits.add(homeVisit);
        return homeVisit;
    }

    public Transfer requestTransfer(String pickupAddress, String destinationName, String destinationAddress,
            VehicleType vehicleType) {
        ensureAcceptingWork();
        Transfer transfer = new Transfer(this, pickupAddress, destinationName, destinationAddress, vehicleType);
        transfers.add(transfer);
        return transfer;
    }

    public void markInProgress() {
        if (incidentStatus == IncidentStatus.OPEN) {
            incidentStatus = IncidentStatus.IN_PROGRESS;
            return;
        }
        if (incidentStatus != IncidentStatus.IN_PROGRESS) {
            throw new CareDeskException(CareDeskException.INVALID_INCIDENT_STATE, "Incident cannot move to in progress");
        }
    }

    public void closeIncident() {
        if (incidentStatus != IncidentStatus.IN_PROGRESS) {
            throw new CareDeskException(CareDeskException.INVALID_INCIDENT_STATE, "Only an in-progress incident can be closed");
        }
        boolean completedPath = false;
        for (HomeVisit homeVisit : visits) {
            VisitStatus visitStatus = homeVisit.getVisitStatus();
            if (visitStatus == VisitStatus.COMPLETED) {
                completedPath = true;
            } else if (visitStatus != VisitStatus.CANCELLED) {
                throw new CareDeskException(CareDeskException.INVALID_INCIDENT_STATE,
                        "Every visit must be completed or cancelled before closing");
            }
        }
        for (Transfer transfer : transfers) {
            TransferStatus transferStatus = transfer.getTransferStatus();
            if (transferStatus == TransferStatus.ARRIVED) {
                completedPath = true;
            } else if (transferStatus != TransferStatus.CANCELLED) {
                throw new CareDeskException(CareDeskException.INVALID_INCIDENT_STATE,
                        "Every transfer must be arrived or cancelled before closing");
            }
        }
        if (!completedPath) {
            throw new CareDeskException(CareDeskException.INVALID_INCIDENT_STATE,
                    "Incident needs a completed visit or an arrived transfer before closing");
        }
        incidentStatus = IncidentStatus.CLOSED;
    }

    public void cancelIncident() {
        if (incidentStatus == IncidentStatus.CLOSED || incidentStatus == IncidentStatus.CANCELLED) {
            throw new CareDeskException(CareDeskException.INVALID_INCIDENT_STATE, "Incident cannot be cancelled");
        }
        for (HomeVisit homeVisit : visits) {
            homeVisit.cancelOpenWork();
        }
        for (Transfer transfer : transfers) {
            transfer.cancelOpenWork();
        }
        incidentStatus = IncidentStatus.CANCELLED;
    }

    public Long getId() {
        return id;
    }

    public Person getPerson() {
        return person;
    }

    public Urgency getUrgency() {
        return urgency;
    }

    public String getSummary() {
        return summary;
    }

    public String getOpenedByUsername() {
        return openedByUsername;
    }

    public IncidentStatus getIncidentStatus() {
        return incidentStatus;
    }

    public List<HomeVisit> getVisits() {
        return List.copyOf(visits);
    }

    public List<Transfer> getTransfers() {
        return List.copyOf(transfers);
    }

    private void ensureAcceptingWork() {
        if (incidentStatus == IncidentStatus.CLOSED || incidentStatus == IncidentStatus.CANCELLED) {
            throw new CareDeskException(CareDeskException.INVALID_INCIDENT_STATE, "Incident is not accepting work");
        }
    }
}
