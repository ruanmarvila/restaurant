package dev.ruancmm.restaurant.products.internal;

import java.math.BigDecimal;
import java.time.Instant;

import dev.ruancmm.restaurant.products.ProductSummary;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "products")
class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private ProductCategory category;

    @Column(nullable = false, length = 150)
    private String name;

    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Boolean available;

    @Column(name = "preparation_time_minutes")
    private Integer preparationTimeMinutes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    
    @Column(name = "updated_at")
    private Instant updatedAt;

    protected Product() {}

    Product(
        ProductCategory category,
        String name,
        String description,
        BigDecimal price,
        Boolean available,
        Integer preparationTimeMinutes
    ) {
        this.category = category;
        setName(name);
        this.description = description;
        setPrice(price);
        setAvailable(available);
        setPreparationTimeMinutes(preparationTimeMinutes);
    }

    void update(
        ProductCategory category,
        String name,
        String description,
        BigDecimal price,
        Boolean available,
        Integer preparationTimeMinutes
    ) {
        this.category = category;
        setName(name);
        this.description = description;
        setPrice(price);
        setAvailable(available);
        setPreparationTimeMinutes(preparationTimeMinutes);
    }

    void enable() { this.available = true; }

    void disable() { this.available = false; }

    void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (name.length() > 150) {
            throw new IllegalArgumentException("name must not be greater then 150");
        }
        this.name = name;
    }

    void setPrice(BigDecimal price) {
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("price must be zero or greater");
        }
        this.price = price;
    }

    void setAvailable(Boolean available) {
        this.available = available != null ? available : true;
    }

    void setPreparationTimeMinutes(Integer preparationTimeMinutes) {
        if (preparationTimeMinutes != null && preparationTimeMinutes < 0) {
            throw new IllegalArgumentException("preparationTimeMinutes must not be negative");
        }
        this.preparationTimeMinutes = preparationTimeMinutes;
    }

    ProductSummary toSummary() {
        return new ProductSummary(id, name, price, available, preparationTimeMinutes);
    }

    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
    }

    Long getId() { return id; }
    ProductCategory getCategory() { return category; }
    String getName() { return name; }
    String getDescription() { return description; }
    BigDecimal getPrice() { return price; }
    Boolean getAvailable() { return available; }
    Integer getPreparationTimeMinutes() { return preparationTimeMinutes; }
    Instant getCreatedAt() { return createdAt; }
    Instant getUpdatedAt() { return updatedAt; }

    Product setId(Long id) { this.id = id; return this; }
}