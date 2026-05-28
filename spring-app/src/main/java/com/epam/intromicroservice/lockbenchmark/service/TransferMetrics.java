package com.epam.intromicroservice.lockbenchmark.service;

import com.epam.intromicroservice.lockbenchmark.strategy.StrategyType;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.Map;

@Service
public class TransferMetrics {

    private final Map<StrategyType, Counter> retryCounters;
    private final Map<StrategyType, Counter> rollbackCounters;

    public TransferMetrics(MeterRegistry meterRegistry) {
        this.retryCounters = registerCounters(meterRegistry, "transfer.retry", "Transfer retries by strategy");
        this.rollbackCounters = registerCounters(meterRegistry, "transfer.rollback", "Transfer rollbacks by strategy");
    }

    public void incrementRetry(StrategyType strategyType) {
        retryCounters.get(strategyType).increment();
    }

    public void incrementRollback(StrategyType strategyType) {
        rollbackCounters.get(strategyType).increment();
    }

    private Map<StrategyType, Counter> registerCounters(MeterRegistry meterRegistry, String name, String description) {
        EnumMap<StrategyType, Counter> counters = new EnumMap<>(StrategyType.class);
        for (StrategyType strategyType : StrategyType.values()) {
            counters.put(strategyType, Counter.builder(name)
                    .description(description)
                    .tag("strategy", strategyType.metricTag())
                    .register(meterRegistry));
        }
        return counters;
    }
}

