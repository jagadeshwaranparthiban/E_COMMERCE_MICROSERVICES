package com.jagadesh.cartService.dto;

import java.math.BigDecimal;

import com.jagadesh.event.product.ProductCategory;

public record CartItemInfoDto(
    Long productId,
    String name,
    String description,
    BigDecimal price,
    ProductCategory category,
    Integer quantity) {
}
