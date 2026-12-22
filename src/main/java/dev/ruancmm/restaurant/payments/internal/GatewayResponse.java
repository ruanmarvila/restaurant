package dev.ruancmm.restaurant.payments.internal;

public record GatewayResponse(String status, String transactionCode) {}