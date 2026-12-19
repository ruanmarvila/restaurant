package dev.ruancmm.restaurant.orders.internal;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

record BillClosingRequest(
    @NotNull
    @PositiveOrZero 
    BigDecimal serviceFee,

    @NotNull
    @PositiveOrZero 
    BigDecimal discount
) {}