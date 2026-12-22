package dev.ruancmm.restaurant.orders.internal;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;

import dev.ruancmm.restaurant.core.ConflictException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "order_items")
class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false)
    private BigDecimal unitPrice;

    private String observation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderItemStatus status = OrderItemStatus.PENDING;

    @Column(name = "preparation_started_at")
    private Instant preparationStartedAt;

    @Column(name = "ready_at")
    private Instant readyAt;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    protected  OrderItem() {}

    OrderItem(
        Order order, 
        Long productId, 
        Integer quantity, 
        BigDecimal unitPrice, 
        String observation, 
        OrderItemStatus status
    ) {
        this.order = order;
        this.productId = productId;
        setQuantity(quantity);
        setUnitPrice(unitPrice);
        this.observation = observation;
        setStatus(status);
    }

    void changeStatus(OrderItemStatus next, Instant now) {
        if (!status.canTransitionTo(next)) {
            throw new ConflictException("Cannot change status from " + this.status + " to " + next);
        }
        this.status = next;

        switch (next) {
            case IN_PREPARATION -> this.preparationStartedAt = now;
            case READY -> this.readyAt = now;
            case DELIVERED -> this.deliveredAt = now;
            default -> { }
        }
    }

    boolean isDelayed(Integer expectedMinutes, Instant now) {
        if (expectedMinutes == null || expectedMinutes < 0) {
            return false;
        }
        return minutesInPreparation(now) > expectedMinutes;
    }

    long minutesInPreparation(Instant now) {
        return Duration.between(preparationStartedAt, now).toMinutes();
    }

    void setQuantity(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("quantity must be greater than zero");
        }
        this.quantity = quantity;
    }

    void setUnitPrice(BigDecimal unitPrice) {
        if (unitPrice == null || unitPrice.signum() < 0) {
            throw new IllegalArgumentException("unit price must be zero or greater");
        }
        this.unitPrice = unitPrice;
    }

    void setStatus(OrderItemStatus status) {
        this.status = status != null ? status : OrderItemStatus.PENDING;
    }

    Long getId() { return id; }
    Order getOrder() { return order; }
    Long getProductId() { return productId; }
    Integer getQuantity() { return quantity; }
    BigDecimal getUnitPrice() { return unitPrice; }
    String getObservation() { return observation; }
    OrderItemStatus getStatus() { return status; }
    Instant getPreparationStartedAt() { return preparationStartedAt; }
    Instant getReadyAt() { return readyAt; }
    Instant getDeliveredAt() { return deliveredAt; }
}
