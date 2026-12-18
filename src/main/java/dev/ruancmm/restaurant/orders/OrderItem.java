package dev.ruancmm.restaurant.orders;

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
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false)
    private BigDecimal unitPrice;

    private String observation;

    @Enumerated(EnumType.STRING)
    private OrderItemStatus status = OrderItemStatus.PENDING;

    @Column(name = "preparation_started_at")
    private Instant preparationStartedAt;

    @Column(name = "ready_at")
    private Instant readyAt;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    public OrderItem() {}

    public OrderItem(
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

    public void changeStatus(OrderItemStatus next, Instant now) {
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

    public boolean isDelayed(Integer expectedMinutes, Instant now) {
        if (expectedMinutes == null || expectedMinutes < 0) {
            return false;
        }
        return minutesInPreparation(now) > expectedMinutes;
    }

    long minutesInPreparation(Instant now) {
        return Duration.between(preparationStartedAt, now).toMinutes();
    }

    public Long getId() {
        return id;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        if (unitPrice == null || unitPrice.signum() < 0) {
            throw new IllegalArgumentException("Unit price must be positive");
        }
        this.unitPrice = unitPrice;
    }

    public String getObservation() {
        return observation;
    }

    public void setObservation(String observation) {
        this.observation = observation;
    }

    public OrderItemStatus getStatus() {
        return status;
    }

    public void setStatus(OrderItemStatus status) {
        this.status = status != null ? status : OrderItemStatus.PENDING;
    }

    public Instant getPreparationStartedAt() {
        return preparationStartedAt;
    }

    public void setPreparationStartedAt(Instant preparationStartedAt) {
        this.preparationStartedAt = preparationStartedAt;
    }

    public Instant getReadyAt() {
        return readyAt;
    }

    public void setReadyAt(Instant readyAt) {
        this.readyAt = readyAt;
    }

    public Instant getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(Instant deliveredAt) {
        this.deliveredAt = deliveredAt;
    }
}
