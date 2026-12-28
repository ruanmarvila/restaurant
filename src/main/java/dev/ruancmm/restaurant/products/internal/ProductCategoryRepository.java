package dev.ruancmm.restaurant.products.internal;

import org.springframework.data.jpa.repository.JpaRepository;

interface ProductCategoryRepository extends JpaRepository<ProductCategory, Long> {
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Long id);
}
