package dev.ruancmm.restaurant.orders;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderItemRequest(
    @NotNull
    @Positive 
    Long productId,

    @Positive
    Integer quantity,
    
    String observation
) {
}
