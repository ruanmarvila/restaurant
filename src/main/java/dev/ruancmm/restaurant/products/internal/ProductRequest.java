package dev.ruancmm.restaurant.products.internal;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

record ProductRequest(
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
) {}
