package com.jagadesh.productCommandService.dto;

import com.jagadesh.event.product.ProductCategory;

import java.math.BigDecimal;

public record ProductResponseDto(
        Long id,
        String name,
        String description,
        ProductCategory category,
        BigDecimal price
) {
}
