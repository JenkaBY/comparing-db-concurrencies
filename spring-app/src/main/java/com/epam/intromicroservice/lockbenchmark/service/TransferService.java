package com.epam.intromicroservice.lockbenchmark.service;

import com.epam.intromicroservice.lockbenchmark.strategy.StrategyType;
import com.epam.intromicroservice.lockbenchmark.strategy.TransferStrategy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class TransferService {

    private final Map<StrategyType, TransferStrategy> strategies;

    public TransferService(List<TransferStrategy> strategyImplementations) {
        EnumMap<StrategyType, TransferStrategy> strategyMap = new EnumMap<>(StrategyType.class);
        for (TransferStrategy strategy : strategyImplementations) {
            strategyMap.put(strategy.type(), strategy);
        }
        this.strategies = Map.copyOf(strategyMap);
    }

    public void transfer(StrategyType strategyType, Long fromId, Long toId, BigDecimal amount, String idempotencyKey) {
        TransferStrategy strategy = strategies.get(strategyType);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported strategy: " + strategyType);
        }
        strategy.transfer(fromId, toId, amount, idempotencyKey);
    }
}

