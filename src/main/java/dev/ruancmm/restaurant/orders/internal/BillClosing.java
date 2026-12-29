package dev.ruancmm.restaurant.orders.internal;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "bill_closings")
class BillClosing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "service_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal serviceFee;

    @Column(nullable = false)
    private BigDecimal discount;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(name = "closed_at", nullable = false, updatable = false)
    private Instant closedAt;

    protected BillClosing() {}

    BillClosing(
        Order order, 
        BigDecimal subtotal, 
        BigDecimal serviceFee, 
        BigDecimal discount, 
        BigDecimal total
    ) {
        this.order = requireOrder(order);
        this.subtotal = requireNonNegative("subtotal", subtotal);
        this.serviceFee = requireNonNegative("service fee", serviceFee);
        this.discount = requireNonNegative("discount", discount);
        this.total = requireNonNegative("total", total);
    }

    private static Order requireOrder(Order order) {
        if (order == null) {
            throw new IllegalArgumentException("order must not be null");
        }
        return order;
    }

    private static BigDecimal requireNonNegative(String field, BigDecimal value) {
        if (value == null || value.signum() < 0) {
            throw new IllegalArgumentException(field + " must be zero or greater");
        }
        return value;
    }

    @PrePersist 
    void prePersist() {
        closedAt = Instant.now();
    }

    Long getId() { return id; }
    Order getOrder() { return order; }
    BigDecimal getSubtotal() { return subtotal; }
    BigDecimal getServiceFee() { return serviceFee; }
    BigDecimal getDiscount() { return discount; }
    BigDecimal getTotal() { return total; }
    Instant getClosedAt() { return closedAt; }
}