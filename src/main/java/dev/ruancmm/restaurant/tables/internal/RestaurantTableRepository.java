package dev.ruancmm.restaurant.tables.internal;

import org.springframework.data.jpa.repository.JpaRepository;

interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    boolean existsByNumber(Integer number);
    boolean existsByNumberAndIdNot(Integer number, Long id);
}