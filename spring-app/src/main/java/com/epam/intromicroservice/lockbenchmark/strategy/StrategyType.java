package com.epam.intromicroservice.lockbenchmark.strategy;

import java.util.Arrays;
import java.util.Locale;

public enum StrategyType {
    PESSIMISTIC,
    OPTIMISTIC,
    REDLOCK,
    SERIALIZABLE;

    public String metricTag() {
        return name().toLowerCase(Locale.ROOT);
    }

    public static StrategyType fromPath(String value) {
        return Arrays.stream(values())
                .filter(strategy -> strategy.name().equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown strategy: " + value));
    }
}

