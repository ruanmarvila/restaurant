package dev.ruancmm.restaurant.products.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductCategoryEntityTest {

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void shouldRejectWhenNameIsInvalid(String name) {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new ProductCategory(name, true)
        );

        assertEquals("name must not be blank", exception.getMessage());
    }

    @Test
    void shouldRejectWhenNameIsTooLong() {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new ProductCategory("a".repeat(101), true)
        );

        assertEquals("name must not be greater then 100", exception.getMessage());
    }

    void shouldUseTrueAsDefaultValueWhenActiveIsNull() {
        ProductCategory category = new ProductCategory("a", null);

        assertEquals(true, category.getActive());
    }
}
