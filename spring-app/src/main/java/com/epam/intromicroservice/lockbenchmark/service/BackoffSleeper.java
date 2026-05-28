package com.epam.intromicroservice.lockbenchmark.service;

import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class BackoffSleeper {

    public void sleep(Duration duration) {
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Thread interrupted during backoff", exception);
        }
    }
}

