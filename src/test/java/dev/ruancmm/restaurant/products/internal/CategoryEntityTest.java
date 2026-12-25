package dev.ruancmm.restaurant.products.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CategoryEntityTest {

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

    @Test
    void shouldUseTrueAsDefaultValueWhenActiveIsNull() {
        ProductCategory category = new ProductCategory("a", null);

        assertTrue(category.getActive());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = " ")
    void shouldRejectUpdateWhenNameIsInvalid(String name) {
        ProductCategory category = new ProductCategory("test", null);
        
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> category.update(name, true)
        );

        assertEquals("name must not be blank", exception.getMessage());
    }

    @Test
    void shouldRejectUpdateWhenNameIsTooLong() {
        ProductCategory category = new ProductCategory("test", null);

        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> category.update("a".repeat(101), true)
        );

        assertEquals("name must not be greater then 100", exception.getMessage());
    }

    @Test
    void shouldUseTrueAsDefaultValueInUpdateWhenActiveIsNull() {
        ProductCategory category = new ProductCategory("test", false);
        category.update("test", null);

        assertTrue(category.getActive());
    }

    @Test
    void shouldDeactivateCategory() {
        ProductCategory category = new ProductCategory("test", true);
        category.deactivate();

        assertFalse(category.getActive());
    }

    @Test
    void shouldActivateCategory() {
        ProductCategory category = new ProductCategory("test", false);
        category.activate();

        assertTrue(category.getActive());
    }
}
