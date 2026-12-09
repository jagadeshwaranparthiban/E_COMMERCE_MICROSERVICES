package com.jagadesh.productCommandService.dto;

import com.jagadesh.event.product.ProductCategory;

import java.math.BigDecimal;

public record ProductUpdateRequestDto(
        String name,
        String description,
        BigDecimal price,
        ProductCategory category
) { }
