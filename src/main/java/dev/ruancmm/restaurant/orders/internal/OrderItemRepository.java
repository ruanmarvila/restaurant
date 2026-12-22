package dev.ruancmm.restaurant.orders.internal;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    List<OrderItem> findByOrderId(Long orderId);

    List<OrderItem> findByStatusOrderByIdAsc(OrderItemStatus status);

    List<OrderItem> findByOrderIdAndStatusNot(Long orderId, OrderItemStatus status);

    boolean existsByOrderIdAndStatusIn(Long orderId, Collection<OrderItemStatus> status);

    @Query(
        """
        SELECT i
        FROM OrderItem i
        JOIN FETCH i.order
        WHERE i.status = :status AND i.preparationStartedAt IS NOT NULL
        ORDER BY i.id
        """)
    List<OrderItem> findItemWithOrder(OrderItemStatus status);
}
