package com.epam.intromicroservice.lockbenchmark.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedissonConfig {

    @Bean(destroyMethod = "shutdown")
    public RedissonClient redissonClient(BenchmarkProperties properties) {
        Config config = new Config();
        config.useSingleServer().setAddress(properties.getRedis().getAddress());
        return Redisson.create(config);
    }
}

