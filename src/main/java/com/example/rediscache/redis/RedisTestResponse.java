package com.example.rediscache.redis;

public record RedisTestResponse(
    String key,
    String value,
    Long ttlSeconds,
    boolean successful){
}
