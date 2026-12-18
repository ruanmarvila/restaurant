package dev.ruancmm.restaurant.orders;

import java.math.BigDecimal;
import java.time.Instant;

import dev.ruancmm.restaurant.tables.TableSummary;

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

    public static BillClosingResponse fromEntity(BillClosing closing, TableSummary table) {
        return new BillClosingResponse(
            closing.getId(),
            closing.getOrder().getId(),
            table.number(),
            closing.getSubtotal(),
            closing.getServiceFee(),
            closing.getDiscount(),
            closing.getTotal(),
            closing.getClosedAt()
        );
    }
}
