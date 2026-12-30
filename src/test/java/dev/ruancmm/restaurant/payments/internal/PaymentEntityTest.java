package dev.ruancmm.restaurant.payments.internal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class PaymentEntityTest {

    @Test
    void shouldCreatePaymentWithPendingStatus() {
        Payment payment = new Payment(1L, PaymentMethod.PIX, BigDecimal.TEN);

        assertEquals(PaymentStatus.PENDING, payment.getStatus());
    }

    @Test
    void shouldApprovePayment() {
        Payment payment = new Payment(1L, PaymentMethod.PIX, BigDecimal.TEN);

        String code = UUID.randomUUID().toString();
        payment.approve(code, Instant.now());

        assertAll(
            () -> assertEquals(code, payment.getExternalTransactionCode()),
            () -> assertEquals(PaymentStatus.APPROVED, payment.getStatus())
        );
    }

    @Test
    void shouldRejectWhenCodeIsNull() {
        Payment payment = new Payment(1L, PaymentMethod.PIX, BigDecimal.TEN);

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> payment.approve(null, Instant.now())
        );

        assertEquals("code must not be null", exception.getMessage());
    }

    @Test
    void shouldRefuseChangeStatusToRefused() {
        Payment payment = new Payment(1L, PaymentMethod.PIX, BigDecimal.TEN);
        payment.refuse();

        assertEquals(PaymentStatus.REFUSED, payment.getStatus());
    }
}
