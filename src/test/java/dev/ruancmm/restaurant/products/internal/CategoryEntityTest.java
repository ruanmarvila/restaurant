package dev.ruancmm.restaurant.products.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class CategoryEntityTest {

    @Test
    void shouldAcceptNameWith100Characters() {
        String name = "a".repeat(100);

        ProductCategory category = new ProductCategory(name, true);

        assertEquals(name, category.getName());
    }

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

        assertEquals("name must not be greater than 100", exception.getMessage());
    }

    @Test
    void shouldUseTrueAsDefaultValueWhenActiveIsNull() {
        ProductCategory category = new ProductCategory("a", null);

        assertTrue(category.getActive());
    }

    @Test
    void shouldUpdateCategory() {
        ProductCategory category = new ProductCategory("old", false);

        category.update("new", true);

        assertEquals("new", category.getName());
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

        assertEquals("name must not be greater than 100", exception.getMessage());
    }

    @Test
    void shouldNotChangeCategoryWhenUpdateNameIsInvalid() {
        ProductCategory category = new ProductCategory("test", false);

        assertThrows(
            IllegalArgumentException.class,
            () -> category.update("", true)
        );

        assertEquals("test", category.getName());
        assertFalse(category.getActive());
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
