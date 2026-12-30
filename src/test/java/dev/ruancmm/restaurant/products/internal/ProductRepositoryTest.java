package dev.ruancmm.restaurant.products.internal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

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

    @Test
    void shouldListProductOrderByCategoryNameAndProductName() {
        List<ProductCategory> categories = categoryRepository.saveAll(List.of(
            new ProductCategory("Entradas", true),
            new ProductCategory("Pratos Principais", true),
            new ProductCategory("Bebidas", true)
        ));

        List<Product> products = List.of(
            new Product(
                categories.get(0), "Batata Fritas", "Porção de Batatas", new BigDecimal("20.90"), true, 15
            ),
            new Product(
                categories.get(1), "Moqueca", "Serve duas pessoas", new BigDecimal("89.90"), true, 45
            ),
            new Product(
                categories.get(1), "Pizza Portuguesa", "Tamanho Família", new BigDecimal("69.50"), true, 28
            ),
            new Product(
                categories.get(2), "Suco de Laranja", "Suco Natural", new BigDecimal("10.00"), true, 5
            )
        );

        repository.saveAll(products);

        List<Product> result = repository.findOrderable();

        assertAll(
            () -> assertEquals(4, result.size()),
            () -> assertEquals("Bebidas", result.get(0).getCategory().getName()),
            () -> assertEquals("Entradas", result.get(1).getCategory().getName()),
            () -> assertEquals("Pratos Principais", result.get(2).getCategory().getName()),
            () -> assertEquals("Moqueca", result.get(2).getName()),
            () -> assertEquals("Pizza Portuguesa", result.get(3).getName())
        );
    }

    @Test
    void shouldReturnOnlyActiveCategories() {
        List<ProductCategory> categories = categoryRepository.saveAll(List.of(
            new ProductCategory("Entradas", true),
            new ProductCategory("Pratos Principais", true),
            new ProductCategory("Bebidas", false)
        ));

        List<Product> products = List.of(
            new Product(
                categories.get(0), "Batata Fritas", "Porção de Batatas", new BigDecimal("20.90"), true, 15
            ),
            new Product(
                categories.get(1), "Moqueca", "Serve duas pessoas", new BigDecimal("89.90"), true, 45
            ),
            new Product(
                categories.get(1), "Pizza Portuguesa", "Tamanho Família", new BigDecimal("69.50"), true, 28
            ),
            new Product(
                categories.get(2), "Suco de Laranja", "Suco Natural", new BigDecimal("10.00"), true, 5
            )
        );

        repository.saveAll(products);

        List<Product> result = repository.findOrderable();

        assertAll(
            () -> assertEquals(3, result.size()),
            () -> assertEquals("Entradas", result.get(0).getCategory().getName()),
            () -> assertEquals("Pratos Principais", result.get(1).getCategory().getName()),
            () -> assertEquals("Moqueca", result.get(1).getName()),
            () -> assertEquals("Pizza Portuguesa", result.get(2).getName())
        );
    }
}
