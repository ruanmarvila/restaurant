package dev.ruancmm.restaurant.orders;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import dev.ruancmm.restaurant.core.exception.InactiveResourceException;
import dev.ruancmm.restaurant.core.exception.ResourceNotFoundException;
import dev.ruancmm.restaurant.tables.RestaurantTable;
import dev.ruancmm.restaurant.tables.RestaurantTableRepository;
import dev.ruancmm.restaurant.tables.TableStatus;

@Service
public class OrderService {

    private final OrderRepository repository;
    private final RestaurantTableRepository tableRepository;

    public OrderService(OrderRepository repository, RestaurantTableRepository tableRepository) {
        this.repository = repository;
        this.tableRepository = tableRepository;
    }

    public OrderResponse open(OrderRequest request) {
        RestaurantTable table = tableRepository.findById(request.tableId())
            .orElseThrow(() -> new ResourceNotFoundException("Restaurant table not found"));

        if (table.getStatus() != TableStatus.FREE) {
            throw new InactiveResourceException("Table is not free");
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
}
