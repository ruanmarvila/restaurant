package dev.ruancmm.restaurant.orders;

import java.math.BigDecimal;

import dev.ruancmm.restaurant.products.ProductSummary;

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

    public static OrderItemResponse fromEntity(OrderItem item, ProductSummary product) {
        BigDecimal total = item.getUnitPrice()
            .multiply(BigDecimal.valueOf(item.getQuantity()));

        return new OrderItemResponse(
            item.getId(),
            item.getOrder().getId(),
            item.getProductId(),
            product.name(),
            item.getQuantity(),
            item.getUnitPrice(),
            total,
            item.getObservation(),
            item.getStatus()
        );
    }
}
