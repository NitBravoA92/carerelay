package io.github.nitbravoa92.carerelay.shared;

import io.github.nitbravoa92.carerelay.incident.Incident;
import io.github.nitbravoa92.carerelay.incident.IncidentRepository;
import io.github.nitbravoa92.carerelay.incident.IncidentStatus;
import io.github.nitbravoa92.carerelay.incident.Urgency;
import io.github.nitbravoa92.carerelay.person.Mobility;
import io.github.nitbravoa92.carerelay.person.Person;
import io.github.nitbravoa92.carerelay.person.PersonRepository;
import io.github.nitbravoa92.carerelay.transfer.Transfer;
import io.github.nitbravoa92.carerelay.transfer.TransferRepository;
import io.github.nitbravoa92.carerelay.transfer.VehicleType;
import io.github.nitbravoa92.carerelay.visit.HomeVisit;
import io.github.nitbravoa92.carerelay.visit.HomeVisitRepository;
import io.github.nitbravoa92.carerelay.visit.VisitStatus;
import io.github.nitbravoa92.carerelay.web.IncidentResponse;
import io.github.nitbravoa92.carerelay.web.PersonResponse;
import io.github.nitbravoa92.carerelay.web.TransferResponse;
import io.github.nitbravoa92.carerelay.web.VisitResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class CareDeskService {

    private final PersonRepository personRepository;
    private final IncidentRepository incidentRepository;
    private final HomeVisitRepository homeVisitRepository;
    private final TransferRepository transferRepository;

    public CareDeskService(PersonRepository personRepository, IncidentRepository incidentRepository,
            HomeVisitRepository homeVisitRepository, TransferRepository transferRepository) {
        this.personRepository = personRepository;
        this.incidentRepository = incidentRepository;
        this.homeVisitRepository = homeVisitRepository;
        this.transferRepository = transferRepository;
    }

    public PersonResponse createPerson(String fullName, String streetAddress, String phoneNumber, Mobility mobility,
            String crewNote) {
        Person person = new Person(fullName, streetAddress, phoneNumber, mobility, crewNote);
        personRepository.save(person);
        return toPersonResponse(person);
    }

    @Transactional(readOnly = true)
    public PersonResponse getPerson(Long personId) {
        return toPersonResponse(requirePerson(personId));
    }

    public IncidentResponse openIncident(Long personId, Urgency urgency, String summary, String openedByUsername) {
        Person person = requirePerson(personId);
        Incident incident = new Incident(person, urgency, summary, openedByUsername);
        incidentRepository.save(incident);
        return toIncidentResponse(incident);
    }

    @Transactional(readOnly = true)
    public List<IncidentResponse> listOpenIncidents(IncidentStatus incidentStatus) {
        return incidentRepository.findByIncidentStatus(incidentStatus).stream()
                .map(this::toIncidentResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public IncidentResponse getIncident(Long incidentId) {
        return toIncidentResponse(requireIncident(incidentId));
    }

    public VisitResponse scheduleVisit(Long incidentId, LocalDateTime windowStart, LocalDateTime windowEnd) {
        Incident incident = requireIncident(incidentId);
        HomeVisit homeVisit = incident.scheduleVisit(windowStart, windowEnd);
        homeVisitRepository.save(homeVisit);
        return toVisitResponse(homeVisit);
    }

    public VisitResponse assignCaregiver(Long visitId, String caregiverUsername) {
        HomeVisit homeVisit = requireVisit(visitId);
        List<HomeVisit> existingActiveVisits = homeVisitRepository.findByCaregiverUsernameAndVisitStatusIn(
                caregiverUsername, List.of(VisitStatus.ASSIGNED, VisitStatus.EN_ROUTE));
        homeVisit.assignCaregiver(caregiverUsername, existingActiveVisits);
        return toVisitResponse(homeVisit);
    }

    public VisitResponse markVisitEnRoute(Long visitId, String actorUsername, boolean coordinator) {
        HomeVisit homeVisit = requireVisit(visitId);
        requireAssignedCaregiver(homeVisit, actorUsername, coordinator, "Only the assigned caregiver can depart this visit");
        homeVisit.depart();
        return toVisitResponse(homeVisit);
    }

    public VisitResponse completeVisit(Long visitId, String actorUsername, boolean coordinator) {
        HomeVisit homeVisit = requireVisit(visitId);
        requireAssignedCaregiver(homeVisit, actorUsername, coordinator, "Only the assigned caregiver can complete this visit");
        homeVisit.completeVisit();
        return toVisitResponse(homeVisit);
    }

    public TransferResponse requestTransfer(Long incidentId, String pickupAddress, String destinationName,
            String destinationAddress, VehicleType vehicleType) {
        Incident incident = requireIncident(incidentId);
        Transfer transfer = incident.requestTransfer(pickupAddress, destinationName, destinationAddress, vehicleType);
        transferRepository.save(transfer);
        return toTransferResponse(transfer);
    }

    public TransferResponse acceptTransfer(Long transferId, String unitCode) {
        Transfer transfer = requireTransfer(transferId);
        transfer.acceptTransfer(unitCode);
        return toTransferResponse(transfer);
    }

    public TransferResponse confirmDestination(Long transferId) {
        Transfer transfer = requireTransfer(transferId);
        transfer.confirmDestination();
        return toTransferResponse(transfer);
    }

    public TransferResponse markTransferPickedUp(Long transferId) {
        Transfer transfer = requireTransfer(transferId);
        transfer.pickUp();
        return toTransferResponse(transfer);
    }

    public TransferResponse markTransferArrived(Long transferId) {
        Transfer transfer = requireTransfer(transferId);
        transfer.arrive();
        return toTransferResponse(transfer);
    }

    public IncidentResponse closeIncident(Long incidentId) {
        Incident incident = requireIncident(incidentId);
        incident.closeIncident();
        return toIncidentResponse(incident);
    }

    private void requireAssignedCaregiver(HomeVisit homeVisit, String actorUsername, boolean coordinator, String message) {
        if (coordinator) {
            return;
        }
        if (!actorUsername.equals(homeVisit.getCaregiverUsername())) {
            throw new DeskAccessDeniedException(message);
        }
    }

    private Person requirePerson(Long personId) {
        return personRepository.findById(personId)
                .orElseThrow(() -> new DeskNotFoundException("Person was not found"));
    }

    private Incident requireIncident(Long incidentId) {
        return incidentRepository.findById(incidentId)
                .orElseThrow(() -> new DeskNotFoundException("Incident was not found"));
    }

    private HomeVisit requireVisit(Long visitId) {
        return homeVisitRepository.findById(visitId)
                .orElseThrow(() -> new DeskNotFoundException("Visit was not found"));
    }

    private Transfer requireTransfer(Long transferId) {
        return transferRepository.findById(transferId)
                .orElseThrow(() -> new DeskNotFoundException("Transfer was not found"));
    }

    private PersonResponse toPersonResponse(Person person) {
        return new PersonResponse(person.getId(), person.getFullName(), person.getStreetAddress(),
                person.getPhoneNumber(), person.getMobility(), person.getCrewNote());
    }

    private VisitResponse toVisitResponse(HomeVisit homeVisit) {
        return new VisitResponse(homeVisit.getId(), homeVisit.getIncident().getId(), homeVisit.getCaregiverUsername(),
                homeVisit.getWindowStart(), homeVisit.getWindowEnd(), homeVisit.getVisitStatus());
    }

    private TransferResponse toTransferResponse(Transfer transfer) {
        return new TransferResponse(transfer.getId(), transfer.getIncident().getId(), transfer.getPickupAddress(),
                transfer.getDestinationName(), transfer.getDestinationAddress(), transfer.getVehicleType(),
                transfer.getUnitCode(), transfer.isDestinationConfirmed(), transfer.getTransferStatus());
    }

    private IncidentResponse toIncidentResponse(Incident incident) {
        List<VisitResponse> visitResponses = incident.getVisits().stream().map(this::toVisitResponse).toList();
        List<TransferResponse> transferResponses = incident.getTransfers().stream().map(this::toTransferResponse).toList();
        return new IncidentResponse(incident.getId(), incident.getPerson().getId(), incident.getUrgency(),
                incident.getSummary(), incident.getOpenedByUsername(), incident.getIncidentStatus(), visitResponses,
                transferResponses);
    }
}
