package dev.ruancmm.restaurant.orders.internal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

record OrderRequest(
    @NotNull
    @Positive
    Long tableId,
    
    String description
) {}