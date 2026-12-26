package dev.ruancmm.restaurant.products.internal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import dev.ruancmm.restaurant.TestcontainersConfiguration;
import jakarta.persistence.EntityManager;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class CategoryRepositoryTest {

    @Autowired
    private ProductCategoryRepository repository;

    @Autowired
    private EntityManager em;

    @Test
    void shouldReturnTrueInExistsByName() {
        ProductCategory category = new ProductCategory("Test", true);
        repository.save(category);
        em.flush();
        em.clear();

        boolean result = repository.existsByName("Test");

        assertTrue(result);
    }

    @Test
    void shouldReturnFalseInExistsByName() {
        boolean result = repository.existsByName("a");

        assertFalse(result);
    }
}