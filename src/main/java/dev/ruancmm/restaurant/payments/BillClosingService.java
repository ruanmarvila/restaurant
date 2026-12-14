package dev.ruancmm.restaurant.payments;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import dev.ruancmm.restaurant.core.exception.ConflictException;
import dev.ruancmm.restaurant.core.exception.ResourceNotFoundException;
import dev.ruancmm.restaurant.orders.Order;
import dev.ruancmm.restaurant.orders.OrderItem;
import dev.ruancmm.restaurant.orders.OrderItemRepository;
import dev.ruancmm.restaurant.orders.OrderItemStatus;
import dev.ruancmm.restaurant.orders.OrderRepository;
import dev.ruancmm.restaurant.orders.OrderStatus;

@Service 
public class BillClosingService {

    private final BillClosingRepository repository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository itemRepository;
    
    public BillClosingService(
        BillClosingRepository repository, 
        OrderRepository orderRepository,
        OrderItemRepository itemRepository
    ) {
        this.repository = repository;
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
    }

    public BillClosingResponse closeBill(Long orderId, BillClosingRequest request) {
        Order order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() == OrderStatus.CLOSED) {
            throw new ConflictException("Order already closed");
        }

        if (order.getStatus() == OrderStatus.CANCELED) {
            throw new ConflictException("Canceled order cannot be closed");
        }

        if (repository.existsByOrderId(orderId)) {
            throw new ConflictException("Already exist a bill closing for this order");
        }

        List<OrderItem> items = itemRepository.findByOrderId(orderId);
        if (items.isEmpty()) {
            throw new ConflictException("Cannot be possible close a order without items");
        }

        List<OrderItem> notDeliveredItems = itemRepository.findByOrderIdAndStatusNot(orderId, OrderItemStatus.PENDING);
        if (notDeliveredItems.isEmpty()) {
            throw new ConflictException("All items can be delivered to closing a bill");
        }

        @SuppressWarnings("null")
        BigDecimal subtotal = items
            .stream()
            .filter(item -> item.getStatus() != OrderItemStatus.CANCELED)
            .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal total = subtotal.add(request.serviceFee().subtract(request.discount()));

        BillClosing closing = new BillClosing(
            order, subtotal, request.serviceFee(), request.discount(), total);

        order.setStatus(OrderStatus.CLOSED);
        order.setClosedAt(Instant.now());

        orderRepository.save(order);
        return BillClosingResponse.fromEntity(repository.save(closing));
    }

    public BillClosingResponse getByOrderId(Long orderId) {
        return BillClosingResponse.fromEntity(repository.findByOrderId(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Bill not found")));
    }

}
