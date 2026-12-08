package dev.ruancmm.restaurant.orders;

import java.math.BigDecimal;

public record KitchenItemResponse(
    Long itemId,
    Long orderId,
    Integer tableNumber,
    String productName,
    Integer quantity,
    String observation,
    BigDecimal unitPrice,
    OrderItemStatus status
) {

    public static KitchenItemResponse fromEntity(OrderItem item) {
        return new KitchenItemResponse(
            item.getId(),
            item.getOrder().getId(),
            item.getOrder().getRestaurantTable().getNumber(),
            item.getProduct().getName(),
            item.getQuantity(),
            item.getObservation(),
            item.getUnitPrice(),
            item.getStatus()
        );
    }
}
