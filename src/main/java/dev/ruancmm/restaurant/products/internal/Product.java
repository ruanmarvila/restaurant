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
        this.category = requireCategory(category);
        this.name = validateName(name);
        this.description = description;
        this.price = validatePrice(price);
        this.available = available != null ? available : true;
        this.preparationTimeMinutes = validatePreparationTime(preparationTimeMinutes);
    }

    void update(
        ProductCategory category,
        String name,
        String description,
        BigDecimal price,
        Boolean available,
        Integer preparationTimeMinutes
    ) {
        ProductCategory validatedCategory = requireCategory(category);
        String validatedName = validateName(name);
        BigDecimal validatedPrice = validatePrice(price);
        Integer validatedTime = validatePreparationTime(preparationTimeMinutes);

        this.category = validatedCategory;
        this.name = validatedName;
        this.description = description;
        this.price = validatedPrice;
        this.available = available != null ? available : true;
        this.preparationTimeMinutes = validatedTime;
    }

    void enable() { this.available = true; }

    void disable() { this.available = false; }

    private static ProductCategory requireCategory(ProductCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("category must not be null");
        }
        return category;
    }

    private static String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (name.length() > 150) {
            throw new IllegalArgumentException("name must not be greater than 150");
        }

        return name;
    }

    private static BigDecimal validatePrice(BigDecimal price) {
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("price must be zero or greater");
        }
        return price;
    }

    private static Integer validatePreparationTime(Integer time) {
        if (time != null && time < 0) {
            throw new IllegalArgumentException("preparationTimeMinutes must not be negative");
        }
        return time;
    }

    ProductSummary toSummary() {
        return new ProductSummary(id, name, price, available, preparationTimeMinutes);
    }

    MenuItemResponse toMenuItem() {
        return new MenuItemResponse(name, description, price, preparationTimeMinutes);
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