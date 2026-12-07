package dev.ruancmm.restaurant.orders;

public record OrderRequest(
    Long tableId,
    String description
) {
}
