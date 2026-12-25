package io.github.nitbravoa92.carerelay.shared;

import io.github.nitbravoa92.carerelay.incident.Incident;
import io.github.nitbravoa92.carerelay.incident.Urgency;
import io.github.nitbravoa92.carerelay.person.Mobility;
import io.github.nitbravoa92.carerelay.person.Person;

public final class DeskFixtures {

    private DeskFixtures() {
    }

    public static Incident openIncident() {
        Person person = new Person("Ada Lopez", "10 Oak Street", "555-0100", Mobility.WALKING, "Ring twice");
        return new Incident(person, Urgency.SAME_DAY, "Morning check-in", "coordinator");
    }
}
