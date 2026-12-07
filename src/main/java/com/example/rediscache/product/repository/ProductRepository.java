package com.example.rediscache.product.repository;

import com.example.rediscache.product.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySlug(String slug);

    boolean existsBySlug(String slug);

    List<Product> findAllByActiveTrue();

    Page<Product> findAllByActiveTrue(Pageable pageable);

    List<Product> findByNameContainingIgnoreCase(String keyword);

    boolean existsBySlugAndIdNot(String slug, Long id);

    List<Product> id(Long id);
}
