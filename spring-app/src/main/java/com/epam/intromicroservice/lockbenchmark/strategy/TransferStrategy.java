package com.epam.intromicroservice.lockbenchmark.strategy;

import java.math.BigDecimal;

public interface TransferStrategy {

    StrategyType type();

    void transfer(Long fromId, Long toId, BigDecimal amount, String idempotencyKey);
}

