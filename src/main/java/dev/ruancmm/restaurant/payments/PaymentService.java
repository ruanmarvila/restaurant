package dev.ruancmm.restaurant.payments;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.ruancmm.restaurant.core.ResourceNotFoundException;
import dev.ruancmm.restaurant.orders.BillClosing;
import dev.ruancmm.restaurant.orders.BillClosingRepository;
import dev.ruancmm.restaurant.orders.Order;
import dev.ruancmm.restaurant.orders.OrderStatus;
import dev.ruancmm.restaurant.tables.internal.RestaurantTable;
import dev.ruancmm.restaurant.tables.internal.TableStatus;

@Service
public class PaymentService {

    private final PaymentClient client;
    private final BillClosingRepository billRepository;
    private final PaymentRepository repository;

    public PaymentService(
        PaymentClient client, 
        BillClosingRepository billRepository, 
        PaymentRepository repository
    ) {
        this.client = client;
        this.billRepository = billRepository;
        this.repository = repository;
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
            order.setStatus(OrderStatus.CLOSED);

            RestaurantTable table = order.getRestaurantTable();
            table.setStatus(TableStatus.FREE);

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
