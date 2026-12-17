package dev.ruancmm.restaurant.payments;

import java.time.Instant;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.ruancmm.restaurant.core.ResourceNotFoundException;
import dev.ruancmm.restaurant.orders.BillClosing;
import dev.ruancmm.restaurant.orders.BillClosingRepository;
import dev.ruancmm.restaurant.orders.Order;
import dev.ruancmm.restaurant.tables.TableApi;
import dev.ruancmm.restaurant.tables.TableSummary;

@Service
public class PaymentService {

    private final PaymentClient client;
    private final BillClosingRepository billRepository;
    private final PaymentRepository repository;
    private final TableApi tableApi;

    public PaymentService(
        PaymentClient client, 
        BillClosingRepository billRepository, 
        PaymentRepository repository,
        TableApi tableApi
    ) {
        this.client = client;
        this.billRepository = billRepository;
        this.repository = repository;
        this.tableApi = tableApi;
    }

    @Transactional
    public void pay(Long orderId, String paymentMethod) {

        BillClosing closing = billRepository.findByOrderId(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        PaymentResponse response = client.process(
            new PaymentRequest(
                closing.getTotal(),
                paymentMethod
            )
        );

        if ("APPROVED".equals(response.status())) {

            Order order = closing.getOrder();
            order.close(Instant.now());

            TableSummary table = tableApi.getById(order.getTableId());
            tableApi.release(table.id());

            Payment payment = new Payment(
                order,
                PaymentMethod.valueOf(paymentMethod),
                PaymentStatus.APPROVED,
                closing.getTotal(),
                closing.getClosedAt()
            );

            repository.save(payment);
        }
    }
}
