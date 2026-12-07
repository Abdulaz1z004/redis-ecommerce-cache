package com.example.rediscache.product.repository;

import com.example.rediscache.product.entity.Product;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import org.springframework.test.context.ActiveProfiles;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class ProductRepositoryTest {

    @Autowired
    private ProductRepository productRepository;


    @Test
    void shouldSaveAndFindProductBySlug() {

        String slug = "test-product-" + UUID.randomUUID();

        Product product = new Product(
                "Test Product",
                slug,
                "Testing description",
                new BigDecimal("199.99"),
                10
        );

        Product saved = productRepository.saveAndFlush(product);


        var result = productRepository.findBySlug(slug);


        assertThat(result).isPresent();

        assertThat(result.orElseThrow().getId())
                .isEqualTo(saved.getId());

        assertThat(result.orElseThrow().getName())
                .isEqualTo("Test Product");
    }


    @Test
    void shouldCheckSlugExcludingCurrentProduct() {

        String slug = "product-" + UUID.randomUUID();

        Product first = productRepository.saveAndFlush(
                new Product(
                        "Product One",
                        slug,
                        "Description",
                        new BigDecimal("100.00"),
                        10
                )
        );

        Product second = productRepository.saveAndFlush(
                new Product(
                        "Product Two",
                        "another-" + UUID.randomUUID(),
                        "Description",
                        new BigDecimal("200.00"),
                        20
                )
        );


        assertThat(
                productRepository.existsBySlugAndIdNot(
                        slug,
                        first.getId()
                )
        ).isFalse();


        assertThat(
                productRepository.existsBySlugAndIdNot(
                        slug,
                        second.getId()
                )
        ).isTrue();
    }


    @Test
    void shouldReturnProductsWithPagination() {

        for (int i = 0; i < 3; i++) {

            productRepository.save(
                    new Product(
                            "Product " + i,
                            "product-" + UUID.randomUUID(),
                            "Description",
                            new BigDecimal("100.00"),
                            10
                    )
            );
        }

        productRepository.flush();


        Page<Product> page =
                productRepository.findAllByActiveTrue(
                        PageRequest.of(0, 2)
                );


        assertThat(page.getContent()).hasSize(2);

        assertThat(page.getTotalElements()).isEqualTo(3);

        assertThat(page.getTotalPages()).isEqualTo(2);
    }
}