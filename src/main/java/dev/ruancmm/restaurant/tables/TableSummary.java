package dev.ruancmm.restaurant.tables;

public record TableSummary(
    Long id,
    Integer number,
    String description,
    Integer capacity
) {}