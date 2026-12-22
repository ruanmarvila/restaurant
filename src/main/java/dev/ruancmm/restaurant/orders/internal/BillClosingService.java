package dev.ruancmm.restaurant.orders.internal;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.ruancmm.restaurant.core.ConflictException;
import dev.ruancmm.restaurant.core.ResourceNotFoundException;
import dev.ruancmm.restaurant.orders.BillSummary;
import dev.ruancmm.restaurant.tables.TableApi;
import dev.ruancmm.restaurant.tables.TableSummary;

@Service 
class BillClosingService {

    private final BillClosingRepository repository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository itemRepository;
    private final TableApi tableApi;
    
    BillClosingService(
        BillClosingRepository repository, 
        OrderRepository orderRepository,
        OrderItemRepository itemRepository,
        TableApi tableApi
    ) {
        this.repository = repository;
        this.orderRepository = orderRepository;
        this.itemRepository = itemRepository;
        this.tableApi = tableApi;
    }

    @Transactional(readOnly = true)
    BillSummary getPayable(Long orderId) {
        Order order = findOrder(orderId);
        order.requirePayable();

        BillClosing bill = repository.findByOrderId(orderId)
            .orElseThrow(() -> new IllegalStateException("Closed order without bill: " + orderId));
        return new BillSummary(orderId, bill.getTotal());
    }

    @Transactional
    BillClosingResponse closeBill(Long orderId, BillClosingRequest request) {
        Order order = findOrder(orderId);
        
        order.close(Instant.now());

        if (repository.existsByOrderId(orderId)) {
            throw new ConflictException("Already exist a bill closing for this order");
        }

        List<OrderItem> items = itemRepository.findByOrderId(orderId);
        if (items.isEmpty()) {
            throw new ConflictException("Cannot be possible close a order without items");
        }

        if (itemRepository.existsByOrderIdAndStatusIn(orderId, OrderItemStatus.openStatus())) {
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

        TableSummary table = tableApi.getById(order.getTableId());

        orderRepository.save(order);
        return BillClosingResponse.fromEntity(repository.save(closing), table);
    }

    @Transactional(readOnly = true)
    BillClosingResponse getByOrderId(Long orderId) {
        BillClosing bill = repository.findByOrderId(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Bill not found"));
        TableSummary table = tableApi.getById(bill.getOrder().getTableId());
        return BillClosingResponse.fromEntity(bill, table);
    }

    private Order findOrder(Long orderId) {
        return orderRepository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
    }
}