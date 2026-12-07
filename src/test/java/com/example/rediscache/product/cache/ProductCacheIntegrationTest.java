
package com.example.rediscache.product.cache;

import com.example.rediscache.product.dto.request.ProductUpdateRequest;
import com.example.rediscache.product.dto.response.ProductResponse;
import com.example.rediscache.product.entity.Product;
import com.example.rediscache.product.repository.ProductRepository;
import com.example.rediscache.product.service.ProductService;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.cache.RedisCache;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@SpringBootTest
@ActiveProfiles("test")
class ProductCacheIntegrationTest {

    private static final String CACHE_PREFIX =
            "joymax::productDetails::";

    @Autowired
    private ProductService productService;

    @MockitoSpyBean
    private ProductRepository productRepository;

    @Autowired
    private CacheManager cacheManager;

    @Autowired
    private StringRedisTemplate redisTemplate;


    // Clear product cache before every test
    @BeforeEach
    void clearCacheBeforeTest() {
        Cache cache = productDetailsCache();
        cache.clear();
    }


    // Clean cache after every test
    @AfterEach
    void clearCacheAfterTest() {
        productDetailsCache().clear();
    }


    private Cache productDetailsCache() {

        Cache cache = cacheManager.getCache("productDetails");

        assertThat(cache).isNotNull();

        return cache;
    }


    private Product createTestProduct() {

        String slug = "test-product-" + UUID.randomUUID();

        Product product = new Product(
                "Test Product",
                slug,
                "Redis caching test product",
                new BigDecimal("199.99"),
                10
        );

        return productRepository.saveAndFlush(product);
    }


    private String redisKey(Long id) {
        return CACHE_PREFIX + id;
    }


    // TEST 1: CACHE HIT AND CACHE MISS

    @Test
    void shouldCacheProductAndAvoidSecondDatabaseQuery() {

        // Arrange
        Product product = createTestProduct();
        Long productId = product.getId();

        Cache cache = productDetailsCache();

        // Start with an empty cache
        cache.evict(productId);

        clearInvocations(productRepository);


        // FIRST REQUEST: CACHE MISS
        long missStart = System.nanoTime();

        ProductResponse firstResponse =
                productService.getById(productId);

        long missTime = System.nanoTime() - missStart;


        // Verify the first request queried PostgreSQL exactly once
        verify(productRepository, times(1))
                .findById(productId);


        // Verify Spring Cache contains the result
        assertThat(cache.get(productId))
                .as("Product must be cached after the first request")
                .isNotNull();


        // Verify actual Redis key
        var keys = redisTemplate.keys(
                "*productDetails*" + productId
        );

        assertThat(keys)
                .as("Redis must contain the product key")
                .isNotNull()
                .hasSize(1);


        // Reset repository invocation counter
        clearInvocations(productRepository);


        // SECOND REQUEST: CACHE HIT
        long hitStart = System.nanoTime();

        ProductResponse secondResponse =
                productService.getById(productId);

        long hitTime = System.nanoTime() - hitStart;


        // Verify both responses are identical
        assertThat(secondResponse)
                .isEqualTo(firstResponse);


        // PostgreSQL must NOT be queried again
        verify(productRepository, never())
                .findById(productId);


        // Print performance
        System.out.printf(
                "Cache MISS: %.3f ms%n",
                missTime / 1_000_000.0
        );

        System.out.printf(
                "Cache HIT: %.3f ms%n",
                hitTime / 1_000_000.0
        );
    }



    // TEST 2: TTL

    @Test
    void shouldSetExpirationForCachedProduct() {

        // Arrange
        Product product = createTestProduct();

        Long productId = product.getId();

        // Act: populate Redis
        ProductResponse response =
                productService.getById(productId);

        // Get configured Redis cache
        Cache cache = productDetailsCache();

        assertThat(cache).isInstanceOf(RedisCache.class);

        RedisCache redisCache = (RedisCache) cache;

        // Read the configured TTL policy
        Duration ttl = redisCache.getCacheConfiguration()
                .getTtlFunction()
                .getTimeToLive(productId, response);

        // Assert
        assertThat(ttl)
                .isEqualTo(Duration.ofMinutes(10));

        // Verify the cached object exists
        assertThat(cache.get(productId)).isNotNull();
    }



    // TEST 3: CACHE EVICTION AFTER UPDATE

    @Test
    void shouldEvictProductCacheAfterUpdate() {

        // 1. Create product
        Product product = createTestProduct();
        Long productId = product.getId();

        clearInvocations(productRepository);


        // 2. First request: CACHE MISS
        ProductResponse first =
                productService.getById(productId);

        verify(productRepository, times(1))
                .findById(productId);


        // 3. Second request: CACHE HIT
        clearInvocations(productRepository);

        ProductResponse cached =
                productService.getById(productId);

        assertThat(cached).isEqualTo(first);

        verify(productRepository, never())
                .findById(productId);


        // 4. Update product
        ProductUpdateRequest request =
                new ProductUpdateRequest(
                        "Updated Product",
                        "updated-product-" + UUID.randomUUID(),
                        "Updated description",
                        new BigDecimal("299.99"),
                        20
                );

        productService.update(productId, request);


        // 5. Reset repository invocation counter
        clearInvocations(productRepository);


        // 6. Request again: SHOULD BE CACHE MISS
        ProductResponse updated =
                productService.getById(productId);


        // 7. Verify PostgreSQL was queried again
        verify(productRepository, times(1))
                .findById(productId);


        // 8. Verify updated information
        assertThat(updated.name())
                .isEqualTo("Updated Product");

        assertThat(updated.price())
                .isEqualByComparingTo("299.99");

        assertThat(updated.stockQuantity())
                .isEqualTo(20);
    }


}
