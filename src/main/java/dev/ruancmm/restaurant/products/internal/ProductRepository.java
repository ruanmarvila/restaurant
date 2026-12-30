package dev.ruancmm.restaurant.products.internal;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsByCategoryId(Long categoryId);

    @Query("""
        SELECT p FROM Product p
        JOIN FETCH p.category c
        WHERE c.active = true AND p.available = true
        ORDER BY c.name, p.name
        """)
    List<Product> findOrderable();
}
