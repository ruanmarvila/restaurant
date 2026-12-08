package dev.ruancmm.restaurant.payments;

import java.math.BigDecimal;
import java.time.Instant;

public record BillClosingResponse(
    Long id,
    Long orderId,
    Integer tableNumber,
    BigDecimal subtotal,
    BigDecimal serviceFee,
    BigDecimal discount,
    BigDecimal total,
    Instant closedAt
) {

    public static BillClosingResponse fromEntity(BillClosing closing) {
        return new BillClosingResponse(
            closing.getId(),
            closing.getOrder().getId(),
            closing.getOrder().getRestaurantTable().getNumber(),
            closing.getSubtotal(),
            closing.getServiceFee(),
            closing.getDiscount(),
            closing.getTotal(),
            closing.getClosedAt()
        );
    }
}
