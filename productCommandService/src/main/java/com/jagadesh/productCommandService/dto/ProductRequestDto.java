package com.jagadesh.productCommandService.dto;

import com.jagadesh.event.product.ProductCategory;
import com.jagadesh.productCommandService.validation.MaxWords;
import com.jagadesh.productCommandService.validation.TitleCase;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ProductRequestDto(
        @NotBlank(message = "Product name must not be blank")
        @TitleCase
        String name,

        @MaxWords(15)
        String description,

        @NotNull(message = "Product price must not be null")
        @DecimalMin(value = "0.0", inclusive = false, message = "Product price must be greater than zero")
        BigDecimal price,

        @NotNull(message = "Product category must not be null")
        ProductCategory category
) {
}
