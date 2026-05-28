package com.epam.intromicroservice.lockbenchmark.strategy;

import com.epam.intromicroservice.lockbenchmark.config.BenchmarkProperties;
import com.epam.intromicroservice.lockbenchmark.service.BackoffSleeper;
import com.epam.intromicroservice.lockbenchmark.service.SerializableFailureClassifier;
import com.epam.intromicroservice.lockbenchmark.service.TransferCoreService;
import com.epam.intromicroservice.lockbenchmark.service.TransferMetrics;
import com.epam.intromicroservice.lockbenchmark.support.SerializableTransferFailedException;
import io.micrometer.core.annotation.Timed;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;

@Service
public class SerializableStrategy implements TransferStrategy {

    private final TransferCoreService transferCoreService;
    private final TransferMetrics transferMetrics;
    private final SerializableFailureClassifier failureClassifier;
    private final BackoffSleeper backoffSleeper;
    private final BenchmarkProperties properties;

    public SerializableStrategy(TransferCoreService transferCoreService,
                                TransferMetrics transferMetrics,
                                SerializableFailureClassifier failureClassifier,
                                BackoffSleeper backoffSleeper,
                                BenchmarkProperties properties) {
        this.transferCoreService = transferCoreService;
        this.transferMetrics = transferMetrics;
        this.failureClassifier = failureClassifier;
        this.backoffSleeper = backoffSleeper;
        this.properties = properties;
    }

    @Override
    public StrategyType type() {
        return StrategyType.SERIALIZABLE;
    }

    @Override
    @Timed(value = "transfer.latency", extraTags = {"strategy", "serializable"}, histogram = true, percentiles = {0.5, 0.95, 0.99})
    public void transfer(Long fromId, Long toId, BigDecimal amount, String idempotencyKey) {
        Duration delay = properties.getSerializable().getInitialBackoff();
        int maxRetries = properties.getSerializable().getMaxRetries();
        int attempt = 0;

        while (true) {
            try {
                transferCoreService.transferSerializable(fromId, toId, amount, idempotencyKey);
                return;
            } catch (RuntimeException exception) {
                if (!failureClassifier.isRetryable(exception)) {
                    throw exception;
                }
                transferMetrics.incrementRollback(type());
                if (attempt >= maxRetries) {
                    throw new SerializableTransferFailedException("Serializable transfer failed after retries", exception);
                }
                attempt++;
                transferMetrics.incrementRetry(type());
                backoffSleeper.sleep(delay);
                delay = delay.multipliedBy(2);
            }
        }
    }
}

