package dev.ruancmm.restaurant.orders.internal;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

interface BillClosingRepository extends JpaRepository<BillClosing, Long> {

    boolean existsByOrderId(Long orderId);

    Optional<BillClosing> findByOrderId(Long orderId);
}