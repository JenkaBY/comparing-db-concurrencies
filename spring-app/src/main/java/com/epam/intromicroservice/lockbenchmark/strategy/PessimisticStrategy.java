package com.epam.intromicroservice.lockbenchmark.strategy;

import com.epam.intromicroservice.lockbenchmark.service.TransferCoreService;
import io.micrometer.core.annotation.Timed;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class PessimisticStrategy implements TransferStrategy {

    private final TransferCoreService transferCoreService;

    public PessimisticStrategy(TransferCoreService transferCoreService) {
        this.transferCoreService = transferCoreService;
    }

    @Override
    public StrategyType type() {
        return StrategyType.PESSIMISTIC;
    }

    @Override
    @Timed(value = "transfer.latency", extraTags = {"strategy", "pessimistic"}, histogram = true, percentiles = {0.5, 0.95, 0.99})
    public void transfer(Long fromId, Long toId, BigDecimal amount, String idempotencyKey) {
        transferCoreService.transferWithPessimisticLocks(fromId, toId, amount, idempotencyKey);
    }
}

