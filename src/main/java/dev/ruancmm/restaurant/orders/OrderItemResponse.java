package dev.ruancmm.restaurant.orders;

import java.math.BigDecimal;

public record OrderItemResponse(
    Long id,
    Long orderId,
    Long productId,
    String productName,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal total,
    String observation,
    OrderItemStatus status
) {

    public static OrderItemResponse fromEntity(OrderItem item) {
        BigDecimal total = item.getUnitPrice()
            .multiply(BigDecimal.valueOf(item.getQuantity()));

        return new OrderItemResponse(
            item.getId(),
            item.getOrder().getId(),
            item.getProduct().getId(),
            item.getProduct().getName(),
            item.getQuantity(),
            item.getUnitPrice(),
            total,
            item.getObservation(),
            item.getStatus()
        );
    }
}
