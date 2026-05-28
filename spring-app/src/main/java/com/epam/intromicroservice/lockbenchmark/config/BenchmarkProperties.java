package com.epam.intromicroservice.lockbenchmark.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "benchmark")
public class BenchmarkProperties {

    private final SerializableRetry serializable = new SerializableRetry();
    private final RedLock redlock = new RedLock();
    private final Redis redis = new Redis();

    public SerializableRetry getSerializable() {
        return serializable;
    }

    public RedLock getRedlock() {
        return redlock;
    }

    public Redis getRedis() {
        return redis;
    }

    public static class SerializableRetry {
        private int maxRetries = 5;
        private Duration initialBackoff = Duration.ofMillis(50);

        public int getMaxRetries() {
            return maxRetries;
        }

        public void setMaxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
        }

        public Duration getInitialBackoff() {
            return initialBackoff;
        }

        public void setInitialBackoff(Duration initialBackoff) {
            this.initialBackoff = initialBackoff;
        }
    }

    public static class RedLock {
        private Duration waitDuration = Duration.ofSeconds(3);
        private Duration leaseDuration = Duration.ofSeconds(10);

        public Duration getWaitDuration() {
            return waitDuration;
        }

        public void setWaitDuration(Duration waitDuration) {
            this.waitDuration = waitDuration;
        }

        public Duration getLeaseDuration() {
            return leaseDuration;
        }

        public void setLeaseDuration(Duration leaseDuration) {
            this.leaseDuration = leaseDuration;
        }
    }

    public static class Redis {
        private String address = "redis://localhost:6379";

        public String getAddress() {
            return address;
        }

        public void setAddress(String address) {
            this.address = address;
        }
    }
}

