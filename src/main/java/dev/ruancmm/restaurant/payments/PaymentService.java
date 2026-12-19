package dev.ruancmm.restaurant.payments;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.ruancmm.restaurant.orders.BillSummary;
import dev.ruancmm.restaurant.orders.OrderApi;

@Service
public class PaymentService {

    private final PaymentClient client;
    private final PaymentRepository repository;
    private final OrderApi orderApi;

    public PaymentService(
        PaymentClient client, 
        PaymentRepository repository,
        OrderApi orderApi
    ) {
        this.client = client;
        this.repository = repository;
        this.orderApi = orderApi;
    }

    @Transactional
    public void pay(Long orderId, String paymentMethod) {

        BillSummary closing = orderApi.getPayableBill(orderId);

        PaymentResponse response = client.process(
            new PaymentRequest(
                closing.total(),
                paymentMethod
            )
        );

        if ("APPROVED".equals(response.status())) {
            orderApi.markPaid(orderId);

            Payment payment = new Payment(
                orderId,
                PaymentMethod.valueOf(paymentMethod),
                PaymentStatus.APPROVED,
                closing.total(),
                Instant.now()
            );

            repository.save(payment);
        }
    }
}
