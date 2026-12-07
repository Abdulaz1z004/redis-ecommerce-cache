
package com.example.rediscache.config;

import com.example.rediscache.product.dto.response.ProductResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.cache.Cache;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.BatchStrategies;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.cache.interceptor.CacheErrorHandler;

import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.Map;

@Configuration(proxyBeanMethods = false)
@EnableCaching
public class RedisCacheConfig implements CachingConfigurer {

    private static final Duration DEFAULT_TTL = Duration.ofMinutes(5);
    private static final Duration PRODUCT_DETAILS_TTL = Duration.ofMinutes(10);




    @Bean
    public RedisCacheManager redisCacheManager(
            RedisConnectionFactory connectionFactory
    ) {

        // 1. Default cache configuration
        RedisCacheConfiguration defaultConfig =
                RedisCacheConfiguration.defaultCacheConfig()

                        // Default expiration: 5 minutes
                        .entryTtl(DEFAULT_TTL)

                        // Don't cache null values
                        .disableCachingNullValues()

                        // Redis key prefix
                        .computePrefixWith(
                                cacheName -> "joymax::" + cacheName + "::"
                        )

                        // Serialize keys as Strings
                        .serializeKeysWith(
                                RedisSerializationContext.SerializationPair
                                        .fromSerializer(
                                                new StringRedisSerializer()
                                        )
                        );


        // 2. JSON serializer for ProductResponse
        JacksonJsonRedisSerializer<ProductResponse> productSerializer =
                new JacksonJsonRedisSerializer<>(
                        ProductResponse.class
                );


        // 3. Product details cache configuration
        RedisCacheConfiguration productDetailsConfig =
                defaultConfig

                        // Product details expire after 10 minutes
                        .entryTtl(PRODUCT_DETAILS_TTL)

                        // Serialize VALUES as ProductResponse JSON
                        .serializeValuesWith(
                                RedisSerializationContext.SerializationPair
                                        .fromSerializer(productSerializer)
                        );


        // 4. Build RedisCacheManager
        return RedisCacheManager.builder(
                        RedisCacheWriter.nonLockingRedisCacheWriter(
                                connectionFactory,
                                BatchStrategies.scan(1000)
                        )
                )
                .cacheDefaults(defaultConfig)

                .withInitialCacheConfigurations(
                        Map.of(
                                "productDetails",
                                productDetailsConfig
                        )
                )

                .transactionAware()

                .enableStatistics()

                .build();
    }

    @Bean
    @Override
    public CacheErrorHandler errorHandler() {
        return new CacheErrorHandler() {
            @Override
            public void handleCacheGetError(RuntimeException exception, Cache cache, Object key) {

            }

            @Override
            public void handleCachePutError(RuntimeException exception, Cache cache, Object key, @Nullable Object value) {

            }

            @Override
            public void handleCacheEvictError(RuntimeException exception, Cache cache, Object key) {

            }

            @Override
            public void handleCacheClearError(RuntimeException exception, Cache cache) {

            }
        };
    }
}
