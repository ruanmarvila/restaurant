package dev.ruancmm.restaurant.payments;

public record PaymentResponse(
    String status,
    String transactionCode
) {
}
