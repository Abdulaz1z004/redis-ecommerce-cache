package com.example.rediscache.product.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(

        Long id,

        String name,

        String slug,

        String description,

        BigDecimal price,

        Integer stockQuantity,

        Boolean active,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}