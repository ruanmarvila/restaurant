package dev.ruancmm.restaurant.products.internal;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductEntityTest {

    private Product product;
    private final ProductCategory category = new ProductCategory("Sobremesas", true);

    @BeforeEach
    void setUp() {
        product = new Product(category, "Pudim", null, new BigDecimal("22.90"), true, null);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void shouldRejectWhenNameIsBlank(String name) {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> product.setName(name)
        );

        assertEquals("name must not be blank", exception.getMessage());
    }

    @Test
    void shouldRejectWhenNameIsTooLong() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> product.setName("a".repeat(151))
        );

        assertEquals("name must not be greater then 150", exception.getMessage());
    }


    @ParameterizedTest
    @MethodSource("invalidValues")
    void shouldRejectWhenPriceIsNullOrNegative(BigDecimal price) {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> product.setPrice(null)
        );

        assertEquals("price must be zero or greater", exception.getMessage());
    }

    @Test
    void shouldUseTrueAsDefaultValueWhenAvailableIsNull() {
        product.setAvailable(false);
        product.setAvailable(null);

        assertEquals(true, product.getAvailable());
    }

    @Test
    void shouldRejectWhenPreparationTimeIsNegative() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> product.setPreparationTimeMinutes(-10)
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

    static Stream<BigDecimal> invalidValues() {
        return Stream.of(
            null,
            BigDecimal.valueOf(-1),
            BigDecimal.valueOf(-10),
            new BigDecimal("-0.01")
        );
    }
}
