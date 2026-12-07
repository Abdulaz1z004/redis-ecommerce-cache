package com.example.rediscache.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.cache.Cache;
import org.springframework.cache.interceptor.CacheErrorHandler;

public class RedisCacheErrorHandler implements CacheErrorHandler {

    private static final Logger log =
            LoggerFactory.getLogger(RedisCacheErrorHandler.class);


    @Override
    public void handleCacheGetError(
            RuntimeException exception,
            Cache cache,
            Object key
    ) {

        log.warn(
                "Redis GET failed. Cache: {}, Key: {}. Falling back to database.",
                cache.getName(),
                key,
                exception
        );

        // Swallow cache GET error.
        // Spring continues with the actual service method.
    }


    @Override
    public void handleCachePutError(
            RuntimeException exception,
            Cache cache,
            Object key,
            Object value
    ) {

        log.warn(
                "Redis PUT failed. Cache: {}, Key: {}.",
                cache.getName(),
                key,
                exception
        );

        // Return the database result even if caching fails.
    }


    @Override
    public void handleCacheEvictError(
            RuntimeException exception,
            Cache cache,
            Object key
    ) {

        log.error(
                "Redis EVICT failed. Cache: {}, Key: {}.",
                cache.getName(),
                key,
                exception
        );

        // Don't silently ignore invalidation failures.
        throw exception;
    }


    @Override
    public void handleCacheClearError(
            RuntimeException exception,
            Cache cache
    ) {

        log.error(
                "Redis CLEAR failed. Cache: {}.",
                cache.getName(),
                exception
        );

        throw exception;
    }
}