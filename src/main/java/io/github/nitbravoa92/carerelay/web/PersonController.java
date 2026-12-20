package io.github.nitbravoa92.carerelay.web;

import io.github.nitbravoa92.carerelay.shared.CareDeskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/people")
class PersonController {

    private final CareDeskService careDeskService;

    PersonController(CareDeskService careDeskService) {
        this.careDeskService = careDeskService;
    }

    @PostMapping
    ResponseEntity<PersonResponse> createPerson(@Valid @RequestBody PersonRequest personRequest) {
        PersonResponse personResponse = careDeskService.createPerson(personRequest.fullName(), personRequest.streetAddress(),
                personRequest.phoneNumber(), personRequest.mobility(), personRequest.crewNote());
        return ResponseEntity.status(HttpStatus.CREATED).body(personResponse);
    }

    @GetMapping
    List<PersonResponse> listPeople() {
        return careDeskService.listPeople();
    }

    @GetMapping("/{personId}")
    PersonResponse getPerson(@PathVariable Long personId) {
        return careDeskService.getPerson(personId);
    }

    @PutMapping("/{personId}")
    PersonResponse revisePerson(@PathVariable Long personId, @Valid @RequestBody PersonRequest personRequest) {
        return careDeskService.revisePerson(personId, personRequest.fullName(), personRequest.streetAddress(),
                personRequest.phoneNumber(), personRequest.mobility(), personRequest.crewNote());
    }
}
