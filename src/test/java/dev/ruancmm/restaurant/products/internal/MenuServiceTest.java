package dev.ruancmm.restaurant.products.internal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MenuServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private MenuService service;

    @Test
    void shouldListMenu() {
        List<ProductCategory> categories = List.of(
            new ProductCategory("Bebidas", true),
            new ProductCategory("Entradas", true),
            new ProductCategory("Pratos Principais", true)
        );

        List<Product> products = List.of(
            new Product(
                categories.get(0), "Suco de Laranja", "Suco Natural", new BigDecimal("10.00"), true, 5
            ),
            new Product(
                categories.get(1), "Batata Fritas", "Porção de Batatas", new BigDecimal("20.90"), true, 15
            ),
            new Product(
                categories.get(2), "Pizza Portuguesa", "Tamanho Família", new BigDecimal("69.50"), true, 28
            )
        );

        when(repository.findOrderable()).thenReturn(products);

        List<MenuCategoryResponse> result = service.menu();

        assertAll(
            () -> assertEquals(3, result.size()),
            () -> assertEquals("Bebidas", result.get(0).name()),
            () -> assertEquals("Suco de Laranja", result.get(0).items().getFirst().name()),
            () -> assertEquals("Suco Natural", result.get(0).items().getFirst().description()),
            () -> assertEquals(new BigDecimal("10.00"), result.get(0).items().getFirst().price()),
            () -> assertEquals(5, result.get(0).items().getFirst().preparationTime()),
            () -> assertEquals("Entradas", result.get(1).name()),
            () -> assertEquals("Pratos Principais", result.get(2).name())
        );
    }
}
