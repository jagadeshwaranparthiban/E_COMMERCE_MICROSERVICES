package com.jagadesh.productCommandService.dto;

import com.jagadesh.event.product.ProductCategory;
import com.jagadesh.productCommandService.validation.MaxWords;
import com.jagadesh.productCommandService.validation.TitleCase;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;

public record ProductUpdateRequestDto(
        @TitleCase
        String name,

        @MaxWords(15)
        String description,

        @DecimalMin(value = "0.0", inclusive = false, message = "Product price must be greater than zero")
        BigDecimal price,

        ProductCategory category
) { }
