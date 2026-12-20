package io.github.nitbravoa92.carerelay.web;

import io.github.nitbravoa92.carerelay.security.DeskRoles;
import io.github.nitbravoa92.carerelay.shared.CareDeskService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/visits")
class VisitController {

    private final CareDeskService careDeskService;

    VisitController(CareDeskService careDeskService) {
        this.careDeskService = careDeskService;
    }

    @GetMapping("/mine")
    List<VisitResponse> myVisits(Authentication authentication) {
        return careDeskService.listMyVisits(authentication.getName());
    }

    @PostMapping("/{visitId}/assignment")
    VisitResponse assignCaregiver(@PathVariable Long visitId, @Valid @RequestBody AssignmentRequest assignmentRequest) {
        return careDeskService.assignCaregiver(visitId, assignmentRequest.caregiverUsername());
    }

    @PostMapping("/{visitId}/departure")
    VisitResponse depart(@PathVariable Long visitId, Authentication authentication) {
        return careDeskService.markVisitEnRoute(visitId, authentication.getName(), DeskRoles.isCoordinator(authentication));
    }

    @PostMapping("/{visitId}/completion")
    VisitResponse completeVisit(@PathVariable Long visitId, Authentication authentication) {
        return careDeskService.completeVisit(visitId, authentication.getName(), DeskRoles.isCoordinator(authentication));
    }
}
