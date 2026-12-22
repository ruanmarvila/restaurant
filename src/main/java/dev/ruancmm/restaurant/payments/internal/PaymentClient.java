package dev.ruancmm.restaurant.payments.internal;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "payment-client", url = "${payment.api.url}")
public interface PaymentClient {

    @PostMapping("/payments/process")
    GatewayResponse process(@RequestBody GatewayRequest request);
}