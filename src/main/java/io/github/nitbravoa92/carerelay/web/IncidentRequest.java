package io.github.nitbravoa92.carerelay.web;

import io.github.nitbravoa92.carerelay.incident.Urgency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record IncidentRequest(
        @NotNull Long personId,
        @NotNull Urgency urgency,
        @NotBlank @Size(max = 500) String summary) {
}
