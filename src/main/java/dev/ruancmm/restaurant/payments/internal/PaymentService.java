package dev.ruancmm.restaurant.payments.internal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.ruancmm.restaurant.orders.BillSummary;
import dev.ruancmm.restaurant.orders.OrderApi;

@Service
class PaymentService {

    private final PaymentGateway gateway;
    private final PaymentRecorder recorder;
    private final OrderApi orderApi;

    PaymentService(
        PaymentGateway gateway,
        PaymentRecorder recorder,
        OrderApi orderApi
    ) {
        this.gateway = gateway;
        this.recorder = recorder;
        this.orderApi = orderApi;
    }

    @Transactional
    PaymentResponse pay(Long orderId, PaymentMethod method) {

        BillSummary bill = orderApi.getPayableBill(orderId);
        Payment attempt = recorder.registerAttempt(orderId, method, bill.total());
        GatewayResult result = gateway.charge(attempt);
        return recorder.complete(attempt.getId(), result);
    }
}