package com.epam.intromicroservice.lockbenchmark.strategy;

import com.epam.intromicroservice.lockbenchmark.domain.Account;
import com.epam.intromicroservice.lockbenchmark.service.TransferCoreService;
import com.epam.intromicroservice.lockbenchmark.service.TransferMetrics;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

class OptimisticStrategyTest {

    @Test
    void shouldRecordRollbackOnOptimisticConflict() {
        TransferCoreService coreService = mock(TransferCoreService.class);
        SimpleMeterRegistry meterRegistry = new SimpleMeterRegistry();
        TransferMetrics metrics = new TransferMetrics(meterRegistry);
        OptimisticStrategy strategy = new OptimisticStrategy(coreService, metrics);

        doThrow(new ObjectOptimisticLockingFailureException(Account.class, 1L))
                .when(coreService)
                .transfer(1L, 2L, BigDecimal.ONE, "id-1");

        assertThatThrownBy(() -> strategy.transfer(1L, 2L, BigDecimal.ONE, "id-1"))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);

        assertThat(meterRegistry.counter("transfer.rollback", "strategy", "optimistic").count()).isEqualTo(1.0d);
    }
}

