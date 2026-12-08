package dev.ruancmm.restaurant.payments;

import java.math.BigDecimal;
import java.time.Instant;

import dev.ruancmm.restaurant.orders.Order;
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
public class BillClosing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;

    @Column(nullable = false)
    private BigDecimal subtotal;

    @Column(name = "service_fee", nullable = false)
    private BigDecimal serviceFee;

    @Column(nullable = false)
    private BigDecimal discount;

    @Column(nullable = false)
    private BigDecimal total;

    @Column(name = "closed_at", nullable = false, updatable = false)
    private Instant closedAt;

    public BillClosing() {}

    public BillClosing(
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
    public void prePersist() {
        closedAt = Instant.now();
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

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        if (subtotal == null || subtotal.signum() < 0) {
            throw new IllegalArgumentException("Subtotal not be must negative");
        }
        this.subtotal = subtotal;
    }

    public BigDecimal getServiceFee() {
        return serviceFee;
    }

    public void setServiceFee(BigDecimal serviceFee) {
        if (serviceFee == null || serviceFee.signum() < 0) {
            throw new IllegalArgumentException("Service fee not be must negative");
        }
        this.serviceFee = serviceFee;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public void setDiscount(BigDecimal discount) {
        if (discount == null || discount.signum() < 0) {
            throw new IllegalArgumentException("Discount not be must negative");
        }
        this.discount = discount;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        if (total == null || total.signum() < 0) {
            throw new IllegalArgumentException("Total not be must negative");
        }
        this.total = total;
    }

    public Instant getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(Instant closedAt) {
        this.closedAt = closedAt;
    }
}
