package com.example.rediscache.product.mapper;

import com.example.rediscache.product.dto.request.ProductCreateRequest;
import com.example.rediscache.product.dto.request.ProductUpdateRequest;
import com.example.rediscache.product.dto.response.ProductResponse;
import com.example.rediscache.product.entity.Product;

import org.springframework.stereotype.Component;

@Component
public class ProductMapper {


    public Product toEntity(ProductCreateRequest request) {

        return new Product(
                request.name().trim(),
                request.slug(),
                request.description(),
                request.price(),
                request.stockQuantity()
        );
    }



    public ProductResponse toResponse(Product product) {

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getSlug(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity(),
                product.getActive(),
                product.getCreatedAt(),
                product.getUpdatedAt()
        );
    }


    public void updateEntity(
            Product product,
            ProductUpdateRequest request
    ) {

        product.updateDetails(
                request.name().trim(),
                request.slug(),
                request.description(),
                request.price(),
                request.stockQuantity()
        );
    }
}