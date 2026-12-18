package dev.ruancmm.restaurant.orders;

import java.math.BigDecimal;

import dev.ruancmm.restaurant.products.ProductSummary;
import dev.ruancmm.restaurant.tables.TableSummary;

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

    public static KitchenItemResponse fromEntity(OrderItem item, TableSummary table, ProductSummary product
    ) {
        return new KitchenItemResponse(
            item.getId(),
            item.getOrder().getId(),
            table.number(),
            product.name(),
            item.getQuantity(),
            item.getObservation(),
            item.getUnitPrice(),
            item.getStatus()
        );
    }
}
