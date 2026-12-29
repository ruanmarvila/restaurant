package dev.ruancmm.restaurant.products.internal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import dev.ruancmm.restaurant.core.ConflictException;
import dev.ruancmm.restaurant.core.ResourceNotFoundException;
import dev.ruancmm.restaurant.products.ProductSummary;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @Mock
    private ProductCategoryRepository categoryRepository;

    @InjectMocks
    private ProductService service;

    private final ProductCategory category = new ProductCategory("Bebidas", true).setId(1L);

    @Test
    void shouldGetProductById() {
        var product = new Product(category, "Suco de Uva", null, new BigDecimal("13.90"), true, null).setId(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(product));

        ProductSummary result = service.getById(1L);

        assertEquals(product.toSummary(), result);

        verify(repository).findById(1L);
    }

    @Test
    void shouldFindAllProductsByIds() {
        List<Product> products = List.of(
            new Product(category, "Suco de Uva", null, new BigDecimal("13.90"), true, null).setId(1L),
            new Product(category, "Suco de Laranja", null, new BigDecimal("13.90"), true, null).setId(2L)
        );
        List<Long> ids = List.of(1L, 2L);

        when(repository.findAllById(ids)).thenReturn(products);

        Map<Long, ProductSummary> result = service.findAllByIds(ids);

        assertEquals(2, result.size());
        assertTrue(result.containsKey(1L));
        assertTrue(result.containsKey(2L));

        verify(repository).findAllById(ids);
    }

    @Test
    void shouldRegisterProduct() {
        var request = new ProductRequest(category.getId(), "Suco de Maracujá", null, new BigDecimal("13.90"), true, null);
        var product = new Product(category, "Suco de Maracujá", null, new BigDecimal("13.90"), true, null).setId(1L);

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        when(repository.save(any(Product.class))).thenReturn(product);

        ProductResponse result = service.register(request);

        assertEquals(ProductResponse.fromEntity(product), result);

        verify(categoryRepository).findById(1L);
        verify(repository).save(any(Product.class));
    }

    @Test
    void shouldRejectRegisterWhenCategoryNotFound() {
        var request = new ProductRequest(category.getId(), "Suco de Maracujá", null, new BigDecimal("13.90"), true, null);

        when(categoryRepository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(
            ResourceNotFoundException.class,
            () -> service.register(request)
        );

        verify(categoryRepository).findById(anyLong());
        verifyNoInteractions(repository);
    }

    @Test
    void shouldListProducts() {
        Pageable pageable = PageRequest.of(0, 10);

        List<Product> products = List.of(
            new Product(category, "Suco de Uva", null, new BigDecimal("13.90"), true, null).setId(1L),
            new Product(category, "Suco de Laranja", null, new BigDecimal("13.90"), true, null).setId(2L)
        );
        Page<Product> pageProducts = new PageImpl<>(products);

        when(repository.findAll(any(Pageable.class))).thenReturn(pageProducts);

        Page<ProductResponse> result = service.list(pageable);

        assertAll(
            () -> assertEquals(2, result.getTotalElements()),
            () -> assertEquals("Suco de Uva", result.getContent().get(0).name()),
            () -> assertEquals("Suco de Laranja", result.getContent().get(1).name())
        );

        verify(repository).findAll(any(Pageable.class));
    }

    @Test
    void shouldFindProductById() {
        var product = new Product(category, "Suco de Uva", null, new BigDecimal("13.90"), true, null).setId(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(product));

        ProductResponse result = service.findById(1L);

        assertEquals(ProductResponse.fromEntity(product), result);

        verify(repository).findById(1L);
    }

    @Test
    void shouldRejectFindByIdWhenProductNotFound() {
        when(repository.findById(anyLong())).thenReturn(Optional.empty());

        assertThrows(
            ResourceNotFoundException.class,
            () -> service.findById(anyLong())
        );

        verify(repository).findById(anyLong());
    }

    @Test
    void shouldUpdateProduct() {
        ProductCategory anotherCategory =
            new ProductCategory("Sobremesas", true).setId(2L);

        var request = new ProductRequest(
            2L, "Suco de Manga", "Suco natural",
            BigDecimal.TEN, false, 15
        );

        var product = new Product(
            category, "Suco de Maracujá", null,
            new BigDecimal("13.90"), true, null
        ).setId(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(product));
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(anotherCategory));

        ProductResponse result = service.update(1L, request);

        assertAll(
            () -> assertEquals("Suco de Manga", result.name()),
            () -> assertEquals("Suco natural", result.description()),
            () -> assertEquals(BigDecimal.TEN, result.price()),
            () -> assertFalse(result.available()),
            () -> assertEquals(15, result.preparationTimeMinutes())
        );

        verify(repository).findById(1L);
        verify(categoryRepository).findById(2L);
    }

    @Test
    void shouldEnableProduct() {
        var product = new Product(category, "Suco de Maracujá", null, new BigDecimal("13.90"), false, null).setId(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(product));

        ProductResponse result = service.enable(1L);

        assertEquals(ProductResponse.fromEntity(product), result);
        assertTrue(result.available());

        verify(repository).findById(1L);
    }

    @Test
    void shouldDisableProduct() {
        var product = new Product(category, "Suco de Maracujá", null, new BigDecimal("13.90"), true, null).setId(1L);

        when(repository.findById(anyLong())).thenReturn(Optional.of(product));

        ProductResponse result = service.disable(anyLong());

        assertEquals(ProductResponse.fromEntity(product), result);
        assertFalse(result.available());

        verify(repository).findById(anyLong());
    }

    @Test
    void shouldDeleteProduct() {
        var product = new Product(category, "Suco de Maracujá", null, new BigDecimal("13.90"), false, null).setId(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(product));

        service.delete(1L);

        verify(repository).delete(product);
        verify(repository).flush(); 
    }

    @Test
    void shouldRejectDeleteWhenProductHasHistory() {
        Product product = new Product(category, "Suco de Maracujá", null, new BigDecimal("13.90"), false, null).setId(1L);

        when(repository.findById(1L))
            .thenReturn(Optional.of(product));

        doThrow(new DataIntegrityViolationException("Foreign key violation"))
            .when(repository).flush();

        ConflictException exception = assertThrows(
            ConflictException.class,
            () -> service.delete(1L)
        );

        assertEquals(
            "Product Suco de Maracujá has already been used. disable is instead.",
            exception.getMessage()
        );

        verify(repository).delete(product);
        verify(repository).flush();
    }
}
