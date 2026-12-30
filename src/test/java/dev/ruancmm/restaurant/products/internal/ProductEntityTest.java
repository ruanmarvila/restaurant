package dev.ruancmm.restaurant.products.internal;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import dev.ruancmm.restaurant.products.ProductSummary;

class ProductEntityTest {

    private Product product;
    private final ProductCategory category = new ProductCategory("Sobremesas", true);

    @BeforeEach
    void setUp() {
        product = new Product(category, "Pudim", null, new BigDecimal("22.90"), true, null);
    }

    @Test
    void shouldRejectWhenCategoryIsNull() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new Product(null, "Pudim", null, new BigDecimal("22.90"), true, null)
        );

        assertEquals("category must not be null", exception.getMessage());
    }

    @Test
    void shouldAcceptNameWith150Characters() {
        String name = "a".repeat(150);

        Product product = new Product(category, name, null, new BigDecimal("22.90"), true, null);

        assertEquals(name, product.getName());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void shouldRejectWhenNameIsBlank(String name) {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new Product(category, name, null, new BigDecimal("22.90"), true, null)
        );

        assertEquals("name must not be blank", exception.getMessage());
    }

    @Test
    void shouldRejectWhenNameIsTooLong() {
        String name = "a".repeat(151);

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new Product(category, name, null, new BigDecimal("22.90"), true, null)
        );

        assertEquals("name must not be greater than 150", exception.getMessage());
    }

    @Test
    void shouldAcceptPriceZero() {
        Product product = new Product(category, "name", null, BigDecimal.ZERO, true, null);

        assertEquals(BigDecimal.ZERO, product.getPrice());
    }

    @ParameterizedTest
    @MethodSource("invalidValues")
    void shouldRejectWhenPriceIsNullOrNegative(BigDecimal price) {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new Product(category, "Pudim", null, price, true, null)
        );

        assertEquals("price must be zero or greater", exception.getMessage());
    }

    @Test
    void shouldUseTrueAsDefaultValueWhenAvailableIsNull() {
        Product product = new Product(category, "Pudim", null, new BigDecimal("22.90"), null, null);

        assertTrue(product.getAvailable());
    }

    @Test
    void shouldAcceptPreparationTimeZero() {
        Product product = new Product(
            category, "Pudim", null, BigDecimal.TEN, true, 0
        );

        assertEquals(0, product.getPreparationTimeMinutes());
    }

    @Test
    void shouldAcceptPreparationTimeNull() {
        assertNull(product.getPreparationTimeMinutes());
    }

    @Test
    void shouldRejectWhenPreparationTimeIsNegative() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new Product(category, "Pudim", null, new BigDecimal("22.90"), true, -10)
        );

        assertEquals("preparationTimeMinutes must not be negative", exception.getMessage());
    }

    @Test
    void shouldDisableProduct() {
        product.disable();

        assertFalse(product.getAvailable());
    }

    @Test
    void shouldEnableProduct() {
        product.disable();
        product.enable();

        assertTrue(product.getAvailable());
    }

    @Test
    void shouldUpdateProductSuccessfully() {
        product.update(category, "Mousse de Limão", null, BigDecimal.TEN, null, 15);

        assertAll(
            () -> assertSame(category, product.getCategory()),
            () -> assertEquals("Mousse de Limão", product.getName()),
            () -> assertNull(product.getDescription()),
            () -> assertEquals(BigDecimal.TEN, product.getPrice()),
            () -> assertTrue(product.getAvailable()),
            () -> assertEquals(15, product.getPreparationTimeMinutes())
        );
    }

    @Test
    void shouldNotUpdateWhenPreparationTimeIsNegative() {
        ProductCategory anotherCategory = new ProductCategory("Bebidas", true);

        assertThrows(
            IllegalArgumentException.class,
            () -> product.update(
                anotherCategory,
                "Mousse de Limão",
                "Nova descrição",
                BigDecimal.TEN,
                false,
                -10
            )
        );

        assertAll(
            () -> assertSame(category, product.getCategory()),
            () -> assertEquals("Pudim", product.getName()),
            () -> assertNull(product.getDescription()),
            () -> assertEquals(new BigDecimal("22.90"), product.getPrice()),
            () -> assertTrue(product.getAvailable()),
            () -> assertNull(product.getPreparationTimeMinutes())
        );
    }

    @Test
    void shouldConvertToProductSummary() {
        product.setId(10L);

        ProductSummary summary = product.toSummary();

        assertAll(
            () -> assertEquals(10L, summary.id()),
            () -> assertEquals("Pudim", summary.name()),
            () -> assertTrue(summary.available())
        );
    }

    @Test
    void shouldConvertToMenuItem() {
        product.update(category, "Pudim", null, new BigDecimal("22.90"), true, 10);
        MenuItemResponse response = product.toMenuItem();

        assertAll(
            () -> assertEquals("Pudim", response.name()),
            () -> assertNull(response.description()),
            () -> assertEquals(new BigDecimal("22.90"), response.price()),
            () -> assertEquals(10, response.preparationTime())
        );
    }

    static Stream<BigDecimal> invalidValues() {
        return Stream.of(
            null,
            BigDecimal.valueOf(-1),
            BigDecimal.valueOf(-10),
            new BigDecimal("-0.01")
        );
    }
}
