package com.epam.intromicroservice.lockbenchmark.strategy;

import com.epam.intromicroservice.lockbenchmark.config.BenchmarkProperties;
import com.epam.intromicroservice.lockbenchmark.service.BackoffSleeper;
import com.epam.intromicroservice.lockbenchmark.service.SerializableFailureClassifier;
import com.epam.intromicroservice.lockbenchmark.service.TransferCoreService;
import com.epam.intromicroservice.lockbenchmark.service.TransferMetrics;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.dao.ConcurrencyFailureException;

import java.math.BigDecimal;
import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class SerializableStrategyTest {

    @Test
    void shouldRetrySerializableConflictsAndRecordMetrics() {
        TransferCoreService coreService = mock(TransferCoreService.class);
        BackoffSleeper sleeper = mock(BackoffSleeper.class);
        SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();
        TransferMetrics metrics = new TransferMetrics(meterRegistry);
        BenchmarkProperties properties = new BenchmarkProperties();
        properties.getSerializable().setMaxRetries(5);
        properties.getSerializable().setInitialBackoff(Duration.ofMillis(1));

        doThrow(new ConcurrencyFailureException("first"))
                .doThrow(new ConcurrencyFailureException("second"))
                .doNothing()
                .when(coreService)
                .transferSerializable(1L, 2L, BigDecimal.TEN, "key-1");

        SerializableStrategy strategy = new SerializableStrategy(
                coreService,
                metrics,
                new SerializableFailureClassifier(),
                sleeper,
                properties
        );

        strategy.transfer(1L, 2L, BigDecimal.TEN, "key-1");

        verify(coreService, times(3)).transferSerializable(1L, 2L, BigDecimal.TEN, "key-1");
        verify(sleeper, times(2)).sleep(any(Duration.class));
        assertThat(meterRegistry.counter("transfer.retry", "strategy", "serializable").count()).isEqualTo(2.0d);
        assertThat(meterRegistry.counter("transfer.rollback", "strategy", "serializable").count()).isEqualTo(2.0d);
    }
}

