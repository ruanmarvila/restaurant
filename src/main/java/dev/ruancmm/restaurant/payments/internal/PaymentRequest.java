package dev.ruancmm.restaurant.payments.internal;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record PaymentRequest(
    @NotNull
    @PositiveOrZero
    BigDecimal amount,

    @NotBlank
    String method
) {}