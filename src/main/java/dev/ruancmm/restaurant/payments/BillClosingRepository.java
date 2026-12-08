package dev.ruancmm.restaurant.payments;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BillClosingRepository extends JpaRepository<BillClosing, Long> {

    boolean existsByOrderId(Long orderId);

    Optional<BillClosing> findByOrderId(Long orderId);
}
