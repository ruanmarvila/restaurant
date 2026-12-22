package dev.ruancmm.restaurant.payments.internal;

import org.springframework.stereotype.Component;

import feign.FeignException;

@Component
class PaymentGateway {

    private final PaymentClient client;

    PaymentGateway(PaymentClient client) {
        this.client = client;
    }

    GatewayResult charge(Payment payment) {
        return toResult(call(payment));
    }

    private GatewayResponse call(Payment payment) {
        try {
            return client.process(new GatewayRequest(
                payment.getOrderId(), payment.getAmount(), payment.getPaymentMethod().name()
            ));
        } catch (FeignException e) {
            throw new GatewayException("Payment API call failed", e);
        }
    }

    static GatewayResult toResult(GatewayResponse response) {
        if (response == null || response.status() == null) {
            throw new GatewayException("Empty response from payment API");
        }
        return switch (response.status()) {
            case "APPROVED" -> new GatewayResult(PaymentStatus.APPROVED, response.transactionCode());
            case "REFUSED" -> new GatewayResult(PaymentStatus.REFUSED, null);
            default -> throw new GatewayException("Unexpected status: " + response.status());
        };
    }
}