package dev.ruancmm.restaurant.products.internal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import dev.ruancmm.restaurant.TestcontainersConfiguration;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class ProductRepositoryTest {

    @Autowired
    private ProductRepository repository;

    @Autowired
    private ProductCategoryRepository categoryRepository;

    @Test
    void shouldReturnTrueWhenCategoryHasProducts() {
        ProductCategory category = categoryRepository.save(
            new ProductCategory("Sobremesas", true)
        );

        Product product = new Product(
            category,
            "Pudim",
            null,
            new BigDecimal("22.90"),
            true,
            null
        );

        repository.save(product);

        repository.flush();

        assertTrue(repository.existsByCategoryId(category.getId()));
    }

    @Test
    void shouldReturnFalseWhenCategoryHasNoProducts() {
        ProductCategory category = categoryRepository.save(
            new ProductCategory("Bebidas", true)
        );

        assertFalse(repository.existsByCategoryId(category.getId()));
    }
}
