package io.github.nitbravoa92.carerelay.transfer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    List<Transfer> findByTransferStatusInOrderByIdAsc(Collection<TransferStatus> transferStatuses);
}
