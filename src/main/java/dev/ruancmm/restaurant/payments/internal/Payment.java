package dev.ruancmm.restaurant.payments.internal;

import java.math.BigDecimal;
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
@Table(name = "payments") 
class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private PaymentStatus status;

    @Column(name = "external_transaction_code", length = 100)
    private String externalTransactionCode;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected  Payment() {}

    Payment(
        Long orderId,
        PaymentMethod paymentMethod,
        BigDecimal amount
    ) {
        this.orderId = orderId;
        this.paymentMethod = paymentMethod;
        this.status = PaymentStatus.PENDING;
        this.amount = amount;
    }

    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
    }

    void approve(String transactionCode, Instant now) {
        if (transactionCode == null) {
            throw new IllegalArgumentException("code must not be null");
        }
        this.externalTransactionCode = transactionCode;
        this.paidAt = now;
        this.status = PaymentStatus.APPROVED;
    }

    void refuse() {
        this.status = PaymentStatus.REFUSED;
    }

    Long getId() { return id; }
    Long getOrderId() { return orderId; }
    BigDecimal getAmount() { return amount; }
    PaymentMethod getPaymentMethod() { return paymentMethod; }
    PaymentStatus getStatus() { return status; } 
    String getExternalTransactionCode() { return externalTransactionCode; }
    Instant getPaidAt() { return paidAt; }
    Instant getCreatedAt() { return createdAt; }

    Payment setId(Long id) { this.id = id; return this; }
}