package com.jagadesh.productCommandService.model;

import com.jagadesh.event.product.ProductCategory;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "product_command")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private long productId;
    private String name;
    private String description;

    @Enumerated(EnumType.STRING)
    private ProductCategory category;

    private BigDecimal price;

    public Product(
            String name,
            String description,
            ProductCategory category,
            BigDecimal price
    ) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
    }
}
