package com.example.rediscache.redis;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Service
public class RedisTestService {

    private final StringRedisTemplate redisTemplate;

    public RedisTestService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public RedisTestResponse testConnection() {

        // 1. Define Redis key and value
        String key = "redis:test:connectivity";
        String expectedValue = "Hello from Spring Boot";

        // 2. Write data into Redis with 2-minute expiration
        redisTemplate.opsForValue()
                .set(key, expectedValue, Duration.ofMinutes(2));

        // 3. Read data from Redis
        String actualValue = redisTemplate.opsForValue()
                .get(key);

        // 4. Check remaining expiration time
        Long ttl = redisTemplate.getExpire(key, TimeUnit.SECONDS);

        // 5. Verify the result
        boolean successful = expectedValue.equals(actualValue);

        return new RedisTestResponse(
                key,
                actualValue,
                ttl,
                successful
        );
    }
}