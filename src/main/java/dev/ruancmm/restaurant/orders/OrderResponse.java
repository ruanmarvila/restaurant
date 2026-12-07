package dev.ruancmm.restaurant.orders;

import java.time.Instant;

public record OrderResponse(
    Long id,
    Long tableId,
    Integer tableNumber,
    Instant openedAt,
    Instant closedAt,
    OrderStatus status,
    String observation
) {

    public static OrderResponse fromEntity(Order order) {
        return new OrderResponse(
            order.getId(),
            order.getRestaurantTable().getId(),
            order.getRestaurantTable().getNumber(),
            order.getOpenedAt(),
            order.getClosedAt(),
            order.getStatus(),
            order.getObservation()
        );
    }
}
