package io.github.nitbravoa92.carerelay.web;

import io.github.nitbravoa92.carerelay.shared.CareDeskService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
class DashboardController {

    private final CareDeskService careDeskService;

    DashboardController(CareDeskService careDeskService) {
        this.careDeskService = careDeskService;
    }

    @GetMapping
    DeskSummary summary() {
        return careDeskService.summarize();
    }
}