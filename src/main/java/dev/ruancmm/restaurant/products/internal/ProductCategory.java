package dev.ruancmm.restaurant.products.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "product_categories")
class ProductCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(nullable = false)
    private Boolean active;

    protected  ProductCategory() {}

    ProductCategory(String name, Boolean active) {
        this.name = validateName(name);
        this.active = active != null ? active : true;
    }

    void update(String name, Boolean active) {
        this.name = validateName(name);
        this.active = active != null ? active : true;
    }

    void deactivate() { this.active = false; }

    void activate() { this.active = true; }

    private static String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (name.length() > 100) {
            throw new IllegalArgumentException("name must not be greater than 100");
        }
        return name;
    }

    Long getId() { return id; }
    String getName() { return name; }
    Boolean getActive() { return active; }

    ProductCategory setId(Long id) { this.id = id; return this;}
}
