package dev.ruancmm.restaurant.products;

import java.math.BigDecimal;

public record ProductSummary(
    Long id,
    String name,
    BigDecimal price,
    Boolean available,
    Integer preparationTimeMinutes
) {
}
