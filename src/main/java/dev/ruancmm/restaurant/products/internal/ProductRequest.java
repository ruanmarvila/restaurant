package dev.ruancmm.restaurant.products.internal;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductRequest(
    @NotNull
    @Positive
    Long categoryId,

    @NotBlank
    @Size(max = 150)
    String name,

    String description,

    @NotNull
    @PositiveOrZero
    BigDecimal price,

    @NotNull
    Boolean available,

    Integer preparationTimeMinutes
) {

    public Product toEntity(ProductCategory category) {
        return new Product(category, name, description, price, available, preparationTimeMinutes);
    }
}
