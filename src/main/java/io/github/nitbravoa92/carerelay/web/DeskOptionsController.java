package io.github.nitbravoa92.carerelay.web;

import io.github.nitbravoa92.carerelay.incident.IncidentStatus;
import io.github.nitbravoa92.carerelay.incident.Urgency;
import io.github.nitbravoa92.carerelay.person.Mobility;
import io.github.nitbravoa92.carerelay.transfer.TransferStatus;
import io.github.nitbravoa92.carerelay.transfer.VehicleType;
import io.github.nitbravoa92.carerelay.visit.VisitStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/options")
class DeskOptionsController {

    @GetMapping
    DeskOptions options() {
        return new DeskOptions(
                CodedLabel.all(Mobility.values()),
                CodedLabel.all(Urgency.values()),
                CodedLabel.all(VehicleType.values()),
                CodedLabel.all(IncidentStatus.values()),
                CodedLabel.all(VisitStatus.values()),
                CodedLabel.all(TransferStatus.values()));
    }

    record DeskOptions(
            List<CodedLabel> mobility,
            List<CodedLabel> urgency,
            List<CodedLabel> vehicleTypes,
            List<CodedLabel> incidentStatuses,
            List<CodedLabel> visitStatuses,
            List<CodedLabel> transferStatuses) {
    }
}
