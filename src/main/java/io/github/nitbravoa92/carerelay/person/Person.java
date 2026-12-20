package io.github.nitbravoa92.carerelay.person;

import jakarta.persistence.Access;
import jakarta.persistence.AccessType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Objects;

@Entity
@Table(name = "person")
@Access(AccessType.FIELD)
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false, length = 200)
    private String fullName;

    @Column(name = "street_address", nullable = false, length = 300)
    private String streetAddress;

    @Column(name = "phone_number", nullable = false, length = 40)
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "mobility", nullable = false, length = 32)
    private Mobility mobility;

    @Column(name = "crew_note", length = 1000)
    private String crewNote;

    protected Person() {
    }

    public Person(String fullName, String streetAddress, String phoneNumber, Mobility mobility, String crewNote) {
        this.fullName = Objects.requireNonNull(fullName, "fullName");
        this.streetAddress = Objects.requireNonNull(streetAddress, "streetAddress");
        this.phoneNumber = Objects.requireNonNull(phoneNumber, "phoneNumber");
        this.mobility = Objects.requireNonNull(mobility, "mobility");
        this.crewNote = crewNote;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getStreetAddress() {
        return streetAddress;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public Mobility getMobility() {
        return mobility;
    }

    public String getCrewNote() {
        return crewNote;
    }

    public void revise(String fullName, String streetAddress, String phoneNumber, Mobility mobility, String crewNote) {
        this.fullName = Objects.requireNonNull(fullName, "fullName");
        this.streetAddress = Objects.requireNonNull(streetAddress, "streetAddress");
        this.phoneNumber = Objects.requireNonNull(phoneNumber, "phoneNumber");
        this.mobility = Objects.requireNonNull(mobility, "mobility");
        this.crewNote = crewNote;
    }
}
