package io.github.nitbravoa92.carerelay.web;

import io.github.nitbravoa92.carerelay.incident.IncidentStatus;
import io.github.nitbravoa92.carerelay.incident.Urgency;

import java.util.List;

public record IncidentResponse(
        Long incidentId,
        Long personId,
        Urgency urgency,
        String urgencyLabel,
        String summary,
        String openedByUsername,
        IncidentStatus incidentStatus,
        String incidentStatusLabel,
        List<VisitResponse> visits,
        List<TransferResponse> transfers) {
}
