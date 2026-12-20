package io.github.nitbravoa92.carerelay.web;

import io.github.nitbravoa92.carerelay.visit.VisitStatus;

import java.time.LocalDateTime;

public record VisitResponse(
        Long visitId,
        Long incidentId,
        String caregiverUsername,
        LocalDateTime windowStart,
        LocalDateTime windowEnd,
        VisitStatus visitStatus,
        String visitStatusLabel) {
}
