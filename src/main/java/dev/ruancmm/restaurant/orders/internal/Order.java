package dev.ruancmm.restaurant.orders.internal;

import java.time.Instant;

import dev.ruancmm.restaurant.core.ConflictException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "table_id", nullable = false)
    private Long tableId;

    @Column(name = "opened_at", nullable = false, updatable = false)
    private Instant openedAt;
    
    @Column(name = "closed_at")
    private Instant closedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrderStatus status;

    private String observation;

    protected Order() {}

    Order(Long tableId, OrderStatus status, String observation) {
        this.tableId = requirePositive(tableId);
        this.status = status != null ? status : OrderStatus.OPEN;
        this.observation = observation;
    }

    void close(Instant now) {
        if (!status.canTransitionTo(OrderStatus.CLOSED)) {
            throw new ConflictException("order is not open");
        }
        this.status = OrderStatus.CLOSED;
        this.closedAt = now;
    }

    void requirePayable() {
        if (!status.canTransitionTo(OrderStatus.PAID)) {
            throw new ConflictException("bill is not closed or was already paid");
        }
    }

    void markPaid() {
        requirePayable();
        this.status = OrderStatus.PAID;
    }

    private static Long requirePositive(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("table id must be positive");
        }
        return id;
    }

    @PrePersist
    void prePersist() {
        openedAt = Instant.now();
    }

    Long getId() { return id; }
    Long getTableId() { return tableId; }
    Instant getOpenedAt() { return openedAt; }
    Instant getClosedAt() { return closedAt; }
    OrderStatus getStatus() { return status; }
    String getObservation() { return observation; }

    Order setId(Long id) { this.id = id; return this; }
}