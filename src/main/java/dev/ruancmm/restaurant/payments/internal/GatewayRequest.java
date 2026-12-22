package dev.ruancmm.restaurant.payments.internal;

import java.math.BigDecimal;

public record GatewayRequest(Long orderId, BigDecimal amount, String method) {}