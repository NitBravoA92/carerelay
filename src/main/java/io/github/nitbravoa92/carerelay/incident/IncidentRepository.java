package io.github.nitbravoa92.carerelay.incident;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncidentRepository extends JpaRepository<Incident, Long> {

    List<Incident> findByIncidentStatus(IncidentStatus incidentStatus);
}
