package dev.ruancmm.restaurant.tables.internal;

import java.util.Set;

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

    void update(Integer number, String description, Integer capacity) {
        Integer validatedNumber = requirePositive(number, "number");
        Integer validatedCapacity = capacity == null
            ? DEFAULT_CAPACITY
            : requirePositive(capacity, "capacity");

        this.number = validatedNumber;
        this.description = description;
        this.capacity = validatedCapacity;
    }

    void occupy() { move(Set.of(TableStatus.FREE), TableStatus.OCCUPIED); }

    void release() {
        if (status == TableStatus.FREE) return;
        move(Set.of(TableStatus.OCCUPIED), TableStatus.FREE);
    }

    void deactivate() {
        if (status == TableStatus.INACTIVE) return;
        move(Set.of(TableStatus.FREE), TableStatus.INACTIVE);
    }

    void activate() {
        if (status != TableStatus.INACTIVE) return;
        this.status = TableStatus.FREE;
    }

    void requireDeletable() {
        if (status == TableStatus.OCCUPIED || status == TableStatus.RESERVED) {
            throw new ConflictException("table " + number + " is in use");
        }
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

    private void move(Set<TableStatus> allowedFrom, TableStatus to) {
        if (!allowedFrom.contains(status)) {
            throw new ConflictException(
                "table " + number + " cannot change from " + status + " to " + to
            );
        }
        this.status = to;
    }

    Long getId() { return id; }
    Integer getNumber() { return number; }
    String getDescription() { return description; }
    Integer getCapacity() { return capacity; }
    TableStatus getStatus() { return status; }

    RestaurantTable setId(Long id) { this.id = id; return this; }
}
