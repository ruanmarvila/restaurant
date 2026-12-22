package dev.ruancmm.restaurant.orders;

import java.math.BigDecimal;

public record BillSummary(
    Long orderId,
    BigDecimal total
) {}