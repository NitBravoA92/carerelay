package io.github.nitbravoa92.carerelay.web;

import io.github.nitbravoa92.carerelay.incident.IncidentStatus;
import io.github.nitbravoa92.carerelay.shared.CareDeskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/incidents")
class IncidentController {

    private final CareDeskService careDeskService;

    IncidentController(CareDeskService careDeskService) {
        this.careDeskService = careDeskService;
    }

    @PostMapping
    ResponseEntity<IncidentResponse> openIncident(@Valid @RequestBody IncidentRequest incidentRequest,
            Authentication authentication) {
        IncidentResponse incidentResponse = careDeskService.openIncident(incidentRequest.personId(), incidentRequest.urgency(),
                incidentRequest.summary(), authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(incidentResponse);
    }

    @GetMapping
    List<IncidentResponse> listIncidents(@RequestParam(name = "status") IncidentStatus status) {
        return careDeskService.listOpenIncidents(status);
    }

    @GetMapping("/{incidentId}")
    IncidentResponse getIncident(@PathVariable Long incidentId) {
        return careDeskService.getIncident(incidentId);
    }

    @PostMapping("/{incidentId}/visits")
    ResponseEntity<VisitResponse> scheduleVisit(@PathVariable Long incidentId, @Valid @RequestBody VisitRequest visitRequest) {
        VisitResponse visitResponse = careDeskService.scheduleVisit(incidentId, visitRequest.windowStart(), visitRequest.windowEnd());
        return ResponseEntity.status(HttpStatus.CREATED).body(visitResponse);
    }

    @PostMapping("/{incidentId}/transfers")
    ResponseEntity<TransferResponse> requestTransfer(@PathVariable Long incidentId,
            @Valid @RequestBody TransferRequest transferRequest) {
        TransferResponse transferResponse = careDeskService.requestTransfer(incidentId, transferRequest.pickupAddress(),
                transferRequest.destinationName(), transferRequest.destinationAddress(), transferRequest.vehicleType());
        return ResponseEntity.status(HttpStatus.CREATED).body(transferResponse);
    }

    @PostMapping("/{incidentId}/closure")
    IncidentResponse closeIncident(@PathVariable Long incidentId) {
        return careDeskService.closeIncident(incidentId);
    }

    @PostMapping("/{incidentId}/cancellation")
    IncidentResponse cancelIncident(@PathVariable Long incidentId) {
        return careDeskService.cancelIncident(incidentId);
    }
}
