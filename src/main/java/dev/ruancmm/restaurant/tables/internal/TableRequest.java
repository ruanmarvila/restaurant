package dev.ruancmm.restaurant.tables.internal;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record TableRequest(
    @NotNull
    @Positive
    Integer number,

    @Size(max = 100)
    String description,

    @Positive
    Integer capacity
) {
}
