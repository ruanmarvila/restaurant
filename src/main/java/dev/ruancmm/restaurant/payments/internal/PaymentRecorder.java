package dev.ruancmm.restaurant.payments.internal;

import java.math.BigDecimal;
import java.time.Instant;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import dev.ruancmm.restaurant.orders.OrderApi;

@Component
class PaymentRecorder {

    private final PaymentRepository repository;
    private final OrderApi orderApi;

    PaymentRecorder(PaymentRepository repository, OrderApi orderApi) {
        this.repository = repository;
        this.orderApi = orderApi;
    }

    @Transactional
    Payment registerAttempt(Long orderId, PaymentMethod method, BigDecimal amount) {
        return repository.save(new Payment(orderId, method, PaymentStatus.PENDING, amount));
    }

    @Transactional
    PaymentResponse complete(Long id, GatewayResult result) {
        Payment payment = repository.findById(id).orElseThrow();
        if (result.approved()) {
            payment.approve(result.transactionCode(), Instant.now());
            orderApi.markPaid(payment.getOrderId());
        } else {
            payment.refuse();
        }

        return PaymentResponse.fromEntity(payment);
    }
}