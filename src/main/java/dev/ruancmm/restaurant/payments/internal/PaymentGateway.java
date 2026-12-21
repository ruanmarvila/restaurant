package dev.ruancmm.restaurant.payments.internal;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class PaymentGateway {

    private final PaymentClient client;

    PaymentGateway(PaymentClient client) {
        this.client = client;
    }

    @Transactional
    GatewayResult charge(Payment payment) {
        PaymentRequest request = new PaymentRequest(payment.getAmount(), payment.getPaymentMethod().name());

        return client.process(request);
    }
}