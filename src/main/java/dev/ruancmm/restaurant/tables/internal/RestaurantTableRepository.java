package dev.ruancmm.restaurant.tables.internal;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    boolean existsByNumber(Integer number);
}
