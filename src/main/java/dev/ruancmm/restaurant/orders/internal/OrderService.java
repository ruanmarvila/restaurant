package dev.ruancmm.restaurant.orders.internal;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.ruancmm.restaurant.core.ConflictException;
import dev.ruancmm.restaurant.core.ResourceNotFoundException;
import dev.ruancmm.restaurant.products.ProductApi;
import dev.ruancmm.restaurant.products.ProductSummary;
import dev.ruancmm.restaurant.tables.TableApi;
import dev.ruancmm.restaurant.tables.TableSummary;

@Service
class OrderService {

    private final OrderRepository repository;
    private final OrderItemRepository itemRepository;
    private final TableApi tableApi;
    private final ProductApi productApi;

    public OrderService(
        OrderRepository repository, 
        OrderItemRepository itemRepository,
        TableApi tableApi,
        ProductApi productApi
    ) {
        this.repository = repository;
        this.itemRepository = itemRepository;
        this.tableApi = tableApi;
        this.productApi = productApi;
    }

    @Transactional
    void markPaid(Long orderId) {
        Order order = find(orderId);
        order.markPaid();
        tableApi.release(order.getTableId());
    }

    @Transactional
    OrderResponse open(OrderRequest request) {
        TableSummary table = tableApi.getById(request.tableId());

        Order order = new Order(table.id(), OrderStatus.OPEN, request.description());
        tableApi.occupy(table.id());

        return OrderResponse.fromEntity(repository.save(order), table);
    }

    @SuppressWarnings("null")
    @Transactional(readOnly = true)
    Page<OrderResponse> list(Pageable pageable) {
        Page<Order> page = repository.findAll(pageable);

        Set<Long> itemIds = page.getContent().stream()
            .map(Order::getTableId)
            .collect(Collectors.toSet());
        
        Map<Long, TableSummary> tables = tableApi.findAllByIds(itemIds);

        return page.map(order -> OrderResponse.fromEntity(order, tables.get(order.getTableId())));
    }

    @Transactional(readOnly = true)
    OrderResponse getById(Long id) {
        Order order = find(id);
        TableSummary table = tableApi.getById(order.getTableId());
        return OrderResponse.fromEntity(order, table);
    }

    @Transactional
    OrderItemResponse addItem(Long orderId, OrderItemRequest request) {
        Order order = find(orderId);

        if (order.getStatus() != OrderStatus.OPEN) {
            throw new ConflictException("Order is not open");
        }

        ProductSummary product = productApi.getById(request.productId());

        if (!product.available()) {
            throw new ConflictException("Product is not available");
        }

        OrderItem item = new OrderItem(
            order, product.id(), request.quantity(), product.price(), 
            request.observation(), OrderItemStatus.PENDING);

        return OrderItemResponse.fromEntity(itemRepository.save(item), product);
    }

    @SuppressWarnings("null")
    @Transactional(readOnly = true)
    List<OrderItemResponse> listItems(Long orderId) {
        List<OrderItem> items = itemRepository.findByOrderId(orderId);

        Set<Long> productIds = items.stream()
            .map(OrderItem::getProductId)
            .collect(Collectors.toSet());

        Map<Long, ProductSummary> products = productApi.findAllByIds(productIds);

        return items.stream()
            .map(item -> OrderItemResponse.fromEntity(item, products.get(item.getProductId())))
            .toList();
    }

    private Order find(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
    }
}