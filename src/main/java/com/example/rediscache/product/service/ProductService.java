package com.example.rediscache.product.service;


import com.example.rediscache.common.exception.DuplicateResourceException;
import com.example.rediscache.common.exception.ResourceNotFoundException;
import com.example.rediscache.product.dto.request.ProductCreateRequest;
import com.example.rediscache.product.dto.request.ProductUpdateRequest;
import com.example.rediscache.product.dto.response.ProductResponse;
import com.example.rediscache.product.entity.Product;
import com.example.rediscache.product.mapper.ProductMapper;
import com.example.rediscache.product.repository.ProductRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductService(ProductRepository productRepository,
                          ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Transactional
    @CacheEvict(
            cacheNames = "productLists",
            allEntries = true
    )
    public ProductResponse create(ProductCreateRequest request) {
        if (productRepository.existsBySlug(request.slug())) {
            throw new DuplicateResourceException(
                    "Product",
                    "slug",
                    request.slug());
        }

        Product product = productMapper.toEntity(request);
        Product savedProduct = productRepository.save(product);

        return productMapper.toResponse(savedProduct);
    }

    @Cacheable(cacheNames = "productDetails", key = "#root.args[0]")
    public ProductResponse getById(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product",
                        "id",
                        id
                ));
        return productMapper.toResponse(product);
    }

    public ProductResponse getBySlug(String slug) {

        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product",
                        "slug",
                        slug
                ));
        return productMapper.toResponse(product);
    }

    public Page<ProductResponse> getAll(Pageable pageable) {
        return productRepository.findAllByActiveTrue(pageable)
                .map(productMapper::toResponse);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(
                    cacheNames = "productDetails",
                    key = "#id"
            ),
            @CacheEvict(
                    cacheNames = "productLists",
                    allEntries = true
            )
    })
    public ProductResponse update(
            Long id,
            ProductUpdateRequest request
    ) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product",
                        "id",
                        id
                ));

        if (productRepository.existsBySlugAndIdNot(
                request.slug(),
                id
        )) {
            throw new DuplicateResourceException(
                    "Product",
                    "slug",
                    request.slug()
            );
        }
        productMapper.updateEntity(product,request);

        return productMapper.toResponse(product);
    }

    @Transactional
    @Caching(evict = {
            @CacheEvict(
                    cacheNames = "productDetails",
                    key = "#id"
            ),
            @CacheEvict(
                    cacheNames = "productLists",
                    allEntries = true
            )
    })
    public void delete(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Product",
                        "id",
                        id
                ));

        productRepository.delete(product);
    }
}
