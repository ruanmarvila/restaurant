package dev.ruancmm.restaurant.orders;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrderId(Long orderId);

    List<OrderItem> findByStatusOrderByIdAsc(OrderItemStatus status);

    List<OrderItem> findByOrderIdAndStatusNot(Long orderId, OrderItemStatus status);
}
