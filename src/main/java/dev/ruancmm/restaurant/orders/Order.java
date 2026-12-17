package dev.ruancmm.restaurant.orders;

import java.time.Instant;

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
public class Order {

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
    private OrderStatus status = OrderStatus.OPEN;

    private String observation;

    protected Order() {}

    public Order(Long tableId, OrderStatus status, String observation) {
        this.tableId = tableId;
        this.status = status;
        this.observation = observation;
    }

    public void close(Instant now) {
        this.status = OrderStatus.CANCELED;
        this.closedAt = now;
    }

    @PrePersist
    public void prePersist() {
        openedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getTableId() {
        return tableId;
    }

    public Instant getOpenedAt() {
        return openedAt;
    }

    public Instant getClosedAt() {
        return closedAt;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getObservation() {
        return observation;
    }
}
