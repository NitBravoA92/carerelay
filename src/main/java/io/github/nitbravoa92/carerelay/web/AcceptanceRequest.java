package io.github.nitbravoa92.carerelay.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AcceptanceRequest(@NotBlank @Size(max = 50) String unitCode) {
}
