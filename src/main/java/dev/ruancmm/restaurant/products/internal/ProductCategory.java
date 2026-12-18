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

    private String validateName(String name) {
        if (name == null || name.length() == 0) {
            throw new IllegalArgumentException("Name not must be blank");
        }
        if (name.length() > 100) {
            throw new IllegalArgumentException("Name not must be greater then 100");
        }
        return name;
    }

    Long getId() {
        return id;
    }

    String getName() {
        return name;
    }

    Boolean getActive() {
        return active;
    }
}
