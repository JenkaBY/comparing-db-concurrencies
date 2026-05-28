package com.epam.intromicroservice.lockbenchmark.api;

import com.epam.intromicroservice.lockbenchmark.service.TransferService;
import com.epam.intromicroservice.lockbenchmark.strategy.StrategyType;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping("/{strategy}/transfers")
    public ResponseEntity<Void> transfer(@PathVariable String strategy,
                                         @RequestHeader("Idempotency-Key") String idempotencyKey,
                                         @Valid @RequestBody TransferRequest request) {
        transferService.transfer(
                StrategyType.fromPath(strategy),
                request.fromId(),
                request.toId(),
                request.amount(),
                idempotencyKey
        );
        return ResponseEntity.ok().build();
    }
}
