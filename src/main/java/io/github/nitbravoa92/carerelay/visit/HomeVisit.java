package io.github.nitbravoa92.carerelay.visit;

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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "home_visit")
@Access(AccessType.FIELD)
public class HomeVisit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "incident_id", nullable = false)
    private Incident incident;

    @Column(name = "caregiver_username", length = 100)
    private String caregiverUsername;

    @Column(name = "window_start", nullable = false)
    private LocalDateTime windowStart;

    @Column(name = "window_end", nullable = false)
    private LocalDateTime windowEnd;

    @Enumerated(EnumType.STRING)
    @Column(name = "visit_status", nullable = false, length = 32)
    private VisitStatus visitStatus;

    protected HomeVisit() {
    }

    public HomeVisit(Incident incident, LocalDateTime windowStart, LocalDateTime windowEnd) {
        this.incident = Objects.requireNonNull(incident, "incident");
        this.windowStart = Objects.requireNonNull(windowStart, "windowStart");
        this.windowEnd = Objects.requireNonNull(windowEnd, "windowEnd");
        this.visitStatus = VisitStatus.REQUESTED;
    }

    public boolean hasOverlappingWindow(HomeVisit other) {
        Objects.requireNonNull(other, "other");
        return windowStart.isBefore(other.windowEnd) && other.windowStart.isBefore(windowEnd);
    }

    public void assignCaregiver(String caregiverUsername, List<HomeVisit> existingActiveVisits) {
        if (visitStatus != VisitStatus.REQUESTED) {
            throw new CareDeskException(CareDeskException.INVALID_VISIT_STATE, "Only a requested visit can be assigned");
        }
        if (caregiverUsername == null || caregiverUsername.isBlank()) {
            throw new CareDeskException(CareDeskException.INVALID_VISIT_STATE, "Caregiver username is required");
        }
        Objects.requireNonNull(existingActiveVisits, "existingActiveVisits");
        for (HomeVisit existingVisit : existingActiveVisits) {
            if (existingVisit == this || (id != null && id.equals(existingVisit.getId()))) {
                continue;
            }
            boolean sameCaregiver = caregiverUsername.equals(existingVisit.getCaregiverUsername());
            boolean activeVisit = existingVisit.getVisitStatus() == VisitStatus.ASSIGNED
                    || existingVisit.getVisitStatus() == VisitStatus.EN_ROUTE;
            if (sameCaregiver && activeVisit && existingVisit.hasOverlappingWindow(this)) {
                throw new CareDeskException(CareDeskException.CAREGIVER_ALREADY_BOOKED,
                        "Caregiver already has a visit in that window");
            }
        }
        incident.markInProgress();
        this.caregiverUsername = caregiverUsername;
        this.visitStatus = VisitStatus.ASSIGNED;
    }

    public void depart() {
        if (visitStatus != VisitStatus.ASSIGNED) {
            throw new CareDeskException(CareDeskException.INVALID_VISIT_STATE, "Only an assigned visit can depart");
        }
        visitStatus = VisitStatus.EN_ROUTE;
    }

    public void completeVisit() {
        if (visitStatus != VisitStatus.EN_ROUTE) {
            throw new CareDeskException(CareDeskException.INVALID_VISIT_STATE, "Only an en-route visit can be completed");
        }
        visitStatus = VisitStatus.COMPLETED;
    }

    public void cancelVisit() {
        if (visitStatus != VisitStatus.REQUESTED && visitStatus != VisitStatus.ASSIGNED) {
            throw new CareDeskException(CareDeskException.INVALID_VISIT_STATE,
                    "Only a requested or assigned visit can be cancelled");
        }
        visitStatus = VisitStatus.CANCELLED;
    }

    public void cancelOpenWork() {
        if (visitStatus == VisitStatus.COMPLETED || visitStatus == VisitStatus.CANCELLED) {
            return;
        }
        visitStatus = VisitStatus.CANCELLED;
    }

    public Long getId() {
        return id;
    }

    public Incident getIncident() {
        return incident;
    }

    public String getCaregiverUsername() {
        return caregiverUsername;
    }

    public LocalDateTime getWindowStart() {
        return windowStart;
    }

    public LocalDateTime getWindowEnd() {
        return windowEnd;
    }

    public VisitStatus getVisitStatus() {
        return visitStatus;
    }
}
