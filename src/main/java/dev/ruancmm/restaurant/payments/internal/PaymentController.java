package dev.ruancmm.restaurant.payments.internal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/orders")
class PaymentController {

    private final PaymentService service;

    PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping("/{orderId}/payments")
    ResponseEntity<PaymentResponse> pay(
        @PathVariable Long orderId, 
        @RequestParam PaymentMethod method
    ) {
        PaymentResponse response = service.pay(orderId, method);
        HttpStatus status = response.status() == PaymentStatus.APPROVED
            ? HttpStatus.CREATED
            : HttpStatus.PAYMENT_REQUIRED;
        return ResponseEntity.status(status).body(response);
    }
}