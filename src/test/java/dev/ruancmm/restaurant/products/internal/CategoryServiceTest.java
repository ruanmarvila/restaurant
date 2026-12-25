package dev.ruancmm.restaurant.products.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dev.ruancmm.restaurant.core.ConflictException;
import dev.ruancmm.restaurant.core.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private ProductCategoryRepository repository;

    @InjectMocks
    private ProductCategoryService service;

    @Test
    void shouldRegisterNewCategory() {
        ProductCategoryRequest request = new ProductCategoryRequest("Test", true);
        ProductCategory category = new ProductCategory("Test", true).setId(1L);

        when(repository.existsByName(anyString()))
            .thenReturn(false);

        when(repository.save(any(ProductCategory.class)))
            .thenReturn(category);

        ProductCategoryResponse result = service.register(request);

        assertEquals(ProductCategoryResponse.fromEntity(category), result);

        verify(repository).existsByName(anyString());
        verify(repository).save(any(ProductCategory.class));
    }

    @Test
    void shouldRejectWhenNameAlreadyExists() {
        ProductCategoryRequest request = new ProductCategoryRequest("Test", true);

        when(repository.existsByName(anyString()))
            .thenReturn(true);

        assertThrows(
            ConflictException.class,
            () -> service.register(request)
        );

        verify(repository).existsByName(anyString());
    }

    @Test
    void shouldListAllCategories() {
        List<ProductCategory> categories = List.of(
            new ProductCategory("Test 1", true).setId(1L),
            new ProductCategory("Test 2", false).setId(2L),
            new ProductCategory("Test 3", true).setId(3L)
        );

        when(repository.findAll()).thenReturn(categories);

        List<ProductCategoryResponse> result = service.list();

        assertEquals(categories.stream().map(ProductCategoryResponse::fromEntity).toList(), result);

        verify(repository).findAll();
    }

    @Test
    void shouldGetCategoryById() {
        ProductCategory category = new ProductCategory("Test", true).setId(1L);

        when(repository.findById(anyLong())).thenReturn(Optional.of(category));

        ProductCategoryResponse result = service.getById(anyLong());

        assertEquals(ProductCategoryResponse.fromEntity(category), result);

        verify(repository).findById(anyLong());
    }

    @Test
    void shouldRejectWhenNotFoundCategory() {
        when(repository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(
            ResourceNotFoundException.class,
            () -> service.getById(anyLong())
        );

        verify(repository).findById(anyLong());
    }

    @Test
    void shouldUpdateCategory() {
        ProductCategoryRequest request = new ProductCategoryRequest("Test", true);
        ProductCategory category = new ProductCategory("Test", true).setId(1L);

        when(repository.findById(anyLong())).thenReturn(Optional.of(category));

        ProductCategoryResponse result = service.update(anyLong(), request);

        assertEquals(ProductCategoryResponse.fromEntity(category), result);

        verify(repository).findById(anyLong());
    }

    @Test
    void shouldDeactivateCategory() {
        ProductCategory category = new ProductCategory("Test", true).setId(1L);

        when(repository.findById(anyLong())).thenReturn(Optional.of(category));

        service.deactivate(anyLong());

        assertFalse(category.getActive());

        verify(repository).findById(anyLong());
    }

    @Test
    void shouldActivateCategory() {
        ProductCategory category = new ProductCategory("Test", false).setId(1L);

        when(repository.findById(anyLong())).thenReturn(Optional.of(category));

        service.activate(anyLong());

        assertTrue(category.getActive());

        verify(repository).findById(anyLong());
    }

    @Test
    void shouldDeleteCategory() {
        ProductCategory category = new ProductCategory("Test", false).setId(1L);

        when(repository.findById(anyLong())).thenReturn(Optional.of(category));

        service.delete(anyLong());

        verify(repository).findById(anyLong());
        verify(repository).delete(any(ProductCategory.class));
    }

    @Test
    void shouldRejectDeleteWhenCategoryIsUnactive() {
        ProductCategory category = new ProductCategory("Test", true).setId(1L);

        when(repository.findById(anyLong())).thenReturn(Optional.of(category));

        service.delete(anyLong());

        verify(repository).findById(anyLong());
        verify(repository, never()).delete(any(ProductCategory.class));
    }
}