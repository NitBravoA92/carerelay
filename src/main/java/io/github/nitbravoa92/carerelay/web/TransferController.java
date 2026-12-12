package io.github.nitbravoa92.carerelay.web;

import io.github.nitbravoa92.carerelay.shared.CareDeskService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transfers")
class TransferController {

    private final CareDeskService careDeskService;

    TransferController(CareDeskService careDeskService) {
        this.careDeskService = careDeskService;
    }

    @PostMapping("/{transferId}/acceptance")
    TransferResponse acceptTransfer(@PathVariable Long transferId, @Valid @RequestBody AcceptanceRequest acceptanceRequest) {
        return careDeskService.acceptTransfer(transferId, acceptanceRequest.unitCode());
    }

    @PostMapping("/{transferId}/destination-confirmation")
    TransferResponse confirmDestination(@PathVariable Long transferId) {
        return careDeskService.confirmDestination(transferId);
    }

    @PostMapping("/{transferId}/pickup")
    TransferResponse markTransferPickedUp(@PathVariable Long transferId) {
        return careDeskService.markTransferPickedUp(transferId);
    }

    @PostMapping("/{transferId}/arrival")
    TransferResponse markTransferArrived(@PathVariable Long transferId) {
        return careDeskService.markTransferArrived(transferId);
    }
}
