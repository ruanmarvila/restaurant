package dev.ruancmm.restaurant.orders;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import dev.ruancmm.restaurant.core.ConflictException;
import dev.ruancmm.restaurant.core.ResourceNotFoundException;
import dev.ruancmm.restaurant.products.Product;
import dev.ruancmm.restaurant.products.ProductRepository;
import dev.ruancmm.restaurant.tables.internal.RestaurantTable;
import dev.ruancmm.restaurant.tables.internal.RestaurantTableRepository;
import dev.ruancmm.restaurant.tables.internal.TableStatus;

@Service
public class OrderService {

    private final OrderRepository repository;
    private final RestaurantTableRepository tableRepository;
    private final ProductRepository productRepository;
    private final OrderItemRepository itemRepository;

    public OrderService(
        OrderRepository repository, 
        RestaurantTableRepository tableRepository, 
        ProductRepository productRepository, 
        OrderItemRepository itemRepository
    ) {
        this.repository = repository;
        this.tableRepository = tableRepository;
        this.productRepository = productRepository;
        this.itemRepository = itemRepository;
    }

    public OrderResponse open(OrderRequest request) {
        RestaurantTable table = tableRepository.findById(request.tableId())
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant table not found"));

        if (table.getStatus() != TableStatus.FREE) {
            throw new ConflictException("Table is not free");
        }

        Order order = new Order(table, OrderStatus.OPEN, request.description());

        table.setStatus(TableStatus.OCCUPIED);
        tableRepository.save(table);

        return OrderResponse.fromEntity(repository.save(order));
    }

    public Page<OrderResponse> list(Pageable pageable) {
        return repository.findAll(pageable).map(OrderResponse::fromEntity);
    }

    public OrderResponse getById(Long id) {
        return OrderResponse.fromEntity(repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found")));
    }

    public OrderItemResponse addItem(Long orderId, OrderItemRequest request) {
        Order order = repository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.OPEN) {
            throw new ConflictException("Order is not open");
        }

        Product product = productRepository.findById(request.productId())
            .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

        if (!product.getAvailable()) {
            throw new ConflictException("Product is not available");
        }

        OrderItem item = new OrderItem(
            order, product, request.quantity(), product.getPrice(), 
            request.observation(), OrderItemStatus.PENDING);

        return OrderItemResponse.fromEntity(itemRepository.save(item));
    }

    public List<OrderItemResponse> listItems(Long orderId) {
        repository.findById(orderId)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        return itemRepository.findByOrderId(orderId)
            .stream()
            .map(OrderItemResponse::fromEntity)
            .toList();
    }
}
