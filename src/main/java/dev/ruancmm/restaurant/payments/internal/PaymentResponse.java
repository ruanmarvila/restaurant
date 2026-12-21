package dev.ruancmm.restaurant.payments.internal;

import java.math.BigDecimal;

public record PaymentResponse(
    Long id,
    BigDecimal amount,
    PaymentStatus status
) {

    static PaymentResponse fromEntity(Payment payment) {
        return new PaymentResponse(
            payment.getId(),
            payment.getAmount(),
            payment.getStatus()
        );
    }
}