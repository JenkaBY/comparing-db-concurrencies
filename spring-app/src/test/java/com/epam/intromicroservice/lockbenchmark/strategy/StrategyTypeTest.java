package com.epam.intromicroservice.lockbenchmark.strategy;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StrategyTypeTest {

    @Test
    void shouldResolveStrategyIgnoringCase() {
        assertThat(StrategyType.fromPath("pessimistic")).isEqualTo(StrategyType.PESSIMISTIC);
        assertThat(StrategyType.fromPath("OPTIMISTIC")).isEqualTo(StrategyType.OPTIMISTIC);
        assertThat(StrategyType.fromPath("redlock")).isEqualTo(StrategyType.REDLOCK);
        assertThat(StrategyType.fromPath("serializable")).isEqualTo(StrategyType.SERIALIZABLE);
    }

    @Test
    void shouldFailForUnknownStrategy() {
        assertThatThrownBy(() -> StrategyType.fromPath("unknown"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unknown strategy");
    }
}
