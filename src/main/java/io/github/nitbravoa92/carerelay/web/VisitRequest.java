package io.github.nitbravoa92.carerelay.web;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record VisitRequest(@NotNull LocalDateTime windowStart, @NotNull LocalDateTime windowEnd) {
}
