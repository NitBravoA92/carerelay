package io.github.nitbravoa92.carerelay.visit;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface HomeVisitRepository extends JpaRepository<HomeVisit, Long> {

    List<HomeVisit> findByCaregiverUsernameAndVisitStatusIn(String caregiverUsername, Collection<VisitStatus> visitStatuses);

    List<HomeVisit> findByCaregiverUsernameAndVisitStatusInOrderByWindowStartAsc(
            String caregiverUsername, Collection<VisitStatus> visitStatuses);
}
