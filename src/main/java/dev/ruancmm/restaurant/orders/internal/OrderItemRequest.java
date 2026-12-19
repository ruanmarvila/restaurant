package dev.ruancmm.restaurant.orders.internal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

record OrderItemRequest(
    @NotNull
    @Positive 
    Long productId,

    @Positive
    Integer quantity,
    
    String observation
) {}