package io.github.nitbravoa92.carerelay.web;

import java.util.List;

public record DeskSummary(List<CountBucket> incidentsByStatus, List<CountBucket> incidentsByUrgency, long people) {
}
