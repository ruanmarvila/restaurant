package dev.ruancmm.restaurant.orders;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record BillClosingRequest(
    @NotNull
    @PositiveOrZero 
    BigDecimal serviceFee,

    @NotNull
    @PositiveOrZero 
    BigDecimal discount
) {
}
