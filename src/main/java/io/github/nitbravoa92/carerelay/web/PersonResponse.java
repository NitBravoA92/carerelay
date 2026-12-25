package io.github.nitbravoa92.carerelay.web;

import io.github.nitbravoa92.carerelay.person.Mobility;

public record PersonResponse(
        Long personId,
        String fullName,
        String streetAddress,
        String phoneNumber,
        Mobility mobility,
        String mobilityLabel,
        String crewNote) {
}
