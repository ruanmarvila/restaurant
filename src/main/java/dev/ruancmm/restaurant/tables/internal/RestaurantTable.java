package dev.ruancmm.restaurant.tables.internal;

import dev.ruancmm.restaurant.core.ConflictException;
import dev.ruancmm.restaurant.tables.TableSummary;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "restaurant_tables")
class RestaurantTable {

    private static final int DEFAULT_CAPACITY = 4;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Integer number;

    @Column(length = 100)
    private String description;

    @Column(nullable = false)
    private Integer capacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TableStatus status;

    protected  RestaurantTable() {}

    RestaurantTable(Integer number, String description, Integer capacity) {
        this.number = requirePositive(number, "number");
        this.description = description;
        this.capacity = capacity == null ? DEFAULT_CAPACITY : requirePositive(capacity, "capacity");
        this.status = TableStatus.FREE;
    }

    void occupy() {
        if (this.status != TableStatus.FREE) {
            throw new ConflictException("table " + this.number + " is not free");
        }
        this.status = TableStatus.OCCUPIED;
    }

    void release() {
        if (this.status != TableStatus.OCCUPIED) {
            throw new ConflictException("table " + this.number + " is not occupied");
        }
        this.status = TableStatus.FREE;
    }

    TableSummary toSummary() {
        return new TableSummary(id, number, description, capacity);
    }

    private static Integer requirePositive(Integer value, String field) {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException(field + " must be positive");
        }
        return value;
    }

    Long getId() { return id; }
    Integer getNumber() { return number; }
    String getDescription() { return description; }
    Integer getCapacity() { return capacity; }
    TableStatus getStatus() { return status; }

    // Using in tests
    void setId(Long id) { this.id = id; }
}
