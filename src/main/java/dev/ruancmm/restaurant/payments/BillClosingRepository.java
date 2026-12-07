package dev.ruancmm.restaurant.payments;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BillClosingRepository extends JpaRepository<BillClosing, Long> {
}
