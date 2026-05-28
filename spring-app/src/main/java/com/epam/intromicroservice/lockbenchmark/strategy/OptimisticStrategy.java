package com.epam.intromicroservice.lockbenchmark.strategy;

import com.epam.intromicroservice.lockbenchmark.service.TransferCoreService;
import com.epam.intromicroservice.lockbenchmark.service.TransferMetrics;
import io.micrometer.core.annotation.Timed;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class OptimisticStrategy implements TransferStrategy {

    private final TransferCoreService transferCoreService;
    private final TransferMetrics transferMetrics;

    public OptimisticStrategy(TransferCoreService transferCoreService, TransferMetrics transferMetrics) {
        this.transferCoreService = transferCoreService;
        this.transferMetrics = transferMetrics;
    }

    @Override
    public StrategyType type() {
        return StrategyType.OPTIMISTIC;
    }

    @Override
    @Timed(value = "transfer.latency", extraTags = {"strategy", "optimistic"}, histogram = true, percentiles = {0.5, 0.95, 0.99})
    public void transfer(Long fromId, Long toId, BigDecimal amount, String idempotencyKey) {
        try {
            transferCoreService.transfer(fromId, toId, amount, idempotencyKey);
        } catch (OptimisticLockingFailureException exception) {
            transferMetrics.incrementRollback(type());
            throw exception;
        }
    }
}

