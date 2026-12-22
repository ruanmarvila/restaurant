package dev.ruancmm.restaurant.payments.internal;

public record GatewayResult(
    PaymentStatus status,
    String transactionCode
) {

    boolean approved() {
        return status == PaymentStatus.APPROVED;
    }
}