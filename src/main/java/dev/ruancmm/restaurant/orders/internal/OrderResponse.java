package dev.ruancmm.restaurant.orders.internal;

import java.time.Instant;

import dev.ruancmm.restaurant.tables.TableSummary;

record OrderResponse(
    Long id,
    Long tableId,
    Integer tableNumber,
    Instant openedAt,
    Instant closedAt,
    OrderStatus status,
    String observation
) {
    static OrderResponse fromEntity(Order order, TableSummary table) {
        return new OrderResponse(
            order.getId(),
            order.getTableId(),
            table.number(),
            order.getOpenedAt(),
            order.getClosedAt(),
            order.getStatus(),
            order.getObservation()
        );
    }
}