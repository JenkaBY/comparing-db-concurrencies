package com.epam.intromicroservice.lockbenchmark.service;

import com.epam.intromicroservice.lockbenchmark.strategy.StrategyType;
import com.epam.intromicroservice.lockbenchmark.strategy.TransferStrategy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TransferServiceTest {

    @Test
    void shouldDelegateToSelectedStrategy() {
        TransferStrategy strategy = mock(TransferStrategy.class);
        when(strategy.type()).thenReturn(StrategyType.PESSIMISTIC);
        TransferService transferService = new TransferService(List.of(strategy));

        transferService.transfer(StrategyType.PESSIMISTIC, 1L, 2L, BigDecimal.TEN, "key-1");

        verify(strategy).transfer(1L, 2L, BigDecimal.TEN, "key-1");
    }
}
