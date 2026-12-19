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
        this.order = order;
        setSubtotal(subtotal);
        setServiceFee(serviceFee);
        setDiscount(discount);
        setTotal(total);
    }

    @PrePersist 
    void prePersist() {
        closedAt = Instant.now();
    }

    void setSubtotal(BigDecimal subtotal) {
        if (subtotal == null || subtotal.signum() < 0) {
            throw new IllegalArgumentException("subtotal must be zero or greater");
        }
        this.subtotal = subtotal;
    }

    void setServiceFee(BigDecimal serviceFee) {
        if (serviceFee == null || serviceFee.signum() < 0) {
            throw new IllegalArgumentException("service fee must be zero or greater");
        }
        this.serviceFee = serviceFee;
    }

    void setDiscount(BigDecimal discount) {
        if (discount == null || discount.signum() < 0) {
            throw new IllegalArgumentException("discount must be zero or greater");
        }
        this.discount = discount;
    }
    
    void setTotal(BigDecimal total) {
        if (total == null || total.signum() < 0) {
            throw new IllegalArgumentException("total must be zero or greater");
        }
        this.total = total;
    }

    Long getId() { return id; }
    Order getOrder() { return order; }
    BigDecimal getSubtotal() { return subtotal; }
    BigDecimal getServiceFee() { return serviceFee; }
    BigDecimal getDiscount() { return discount; }
    BigDecimal getTotal() { return total; }
    Instant getClosedAt() { return closedAt; }
}