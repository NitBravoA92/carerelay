package io.github.nitbravoa92.carerelay.web;

import io.github.nitbravoa92.carerelay.person.Mobility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PersonRequest(
        @NotBlank @Size(max = 200) String fullName,
        @NotBlank @Size(max = 300) String streetAddress,
        @NotBlank @Size(max = 40) String phoneNumber,
        @NotNull Mobility mobility,
        @Size(max = 1000) String crewNote) {
}
