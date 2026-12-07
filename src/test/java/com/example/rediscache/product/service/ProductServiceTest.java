package com.example.rediscache.product.service;

import com.example.rediscache.common.exception.DuplicateResourceException;
import com.example.rediscache.common.exception.ResourceNotFoundException;

import com.example.rediscache.product.dto.request.ProductCreateRequest;
import com.example.rediscache.product.dto.response.ProductResponse;

import com.example.rediscache.product.entity.Product;

import com.example.rediscache.product.mapper.ProductMapper;
import com.example.rediscache.product.repository.ProductRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private ProductMapper productMapper;

    @InjectMocks
    private ProductService productService;


    @Test
    void shouldCreateProductSuccessfully() {

        // Arrange
        ProductCreateRequest request = new ProductCreateRequest(
                "Samsung Galaxy S25",
                "samsung-galaxy-s25",
                "Samsung smartphone",
                new BigDecimal("899.99"),
                25
        );

        Product product = new Product(
                "Samsung Galaxy S25",
                "samsung-galaxy-s25",
                "Samsung smartphone",
                new BigDecimal("899.99"),
                25
        );

        ProductResponse expected = new ProductResponse(
                1L,
                "Samsung Galaxy S25",
                "samsung-galaxy-s25",
                "Samsung smartphone",
                new BigDecimal("899.99"),
                25,
                true,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(productRepository.existsBySlug(request.slug()))
                .thenReturn(false);

        when(productMapper.toEntity(request))
                .thenReturn(product);

        when(productRepository.save(product))
                .thenReturn(product);

        when(productMapper.toResponse(product))
                .thenReturn(expected);


        // Act
        ProductResponse result = productService.create(request);


        // Assert
        assertThat(result).isEqualTo(expected);

        verify(productRepository).save(product);

        verify(productRepository).existsBySlug(request.slug());
    }


    @Test
    void shouldThrowExceptionWhenSlugAlreadyExists() {

        ProductCreateRequest request = new ProductCreateRequest(
                "Samsung Galaxy S25",
                "samsung-galaxy-s25",
                "Samsung smartphone",
                new BigDecimal("899.99"),
                25
        );

        when(productRepository.existsBySlug(request.slug()))
                .thenReturn(true);


        assertThatThrownBy(() -> productService.create(request))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already exists");


        verify(productRepository, never()).save(any());

        verifyNoInteractions(productMapper);
    }


    @Test
    void shouldThrowExceptionWhenProductDoesNotExist() {

        when(productRepository.findById(999L))
                .thenReturn(Optional.empty());


        assertThatThrownBy(() -> productService.getById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found");
    }
}