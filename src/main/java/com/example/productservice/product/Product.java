package com.example.productservice.product;

import java.math.BigDecimal;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("products")
public record Product(
        @Id Long id,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        Boolean active
) {
    public Product withId(Long id) {
        return new Product(id, name, description, price, stock, active);
    }
}
