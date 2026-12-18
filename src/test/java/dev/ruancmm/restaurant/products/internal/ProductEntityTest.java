package dev.ruancmm.restaurant.products.internal;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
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

        assertEquals("name not must be blank", exception.getMessage());
    }

    @Test
    void shouldRejectWhenNameIsTooLong() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> product.setName("a".repeat(151))
        );

        assertEquals("name not must be greater then 150", exception.getMessage());
    }


    @Test
    void shouldRejectWhenPriceIsNull() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> product.setPrice(null)
        );

        assertEquals("Price not must be negative", exception.getMessage());
    }

    @Test
    void shouldRejectWhenPriceIsNegative() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> product.setPrice(new BigDecimal("-10.90"))
        );

        assertEquals("Price not must be negative", exception.getMessage());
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

        assertEquals("preparationTimeMinutes not must be negative", exception.getMessage());
    }
}
