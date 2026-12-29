package dev.ruancmm.restaurant.products.internal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import dev.ruancmm.restaurant.core.ConflictException;
import dev.ruancmm.restaurant.core.ResourceNotFoundException;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @MockitoBean
    private ProductService service;

    @Autowired
    private MockMvc mockMvc;

    private static ProductResponse response(long id, boolean available) {
        return new ProductResponse(id, "Moqueca", "Serve duas pessoas",
                new BigDecimal("89.90"), available, 30, 1L, "Pratos Principais", Instant.now());
    }

    @Test
    void shouldRegister() throws Exception {
        when(service.register(any(ProductRequest.class))).thenReturn(response(1L, true));

        mockMvc.perform(post("/products")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "categoryId": 1,
                    "name": "Moqueca",
                    "description": "Serve duas pessoas",
                    "price": 89.90,
                    "available": true,
                    "preparationTimeMinutes": 30
                }
                """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.name").value("Moqueca"))
            .andExpect(jsonPath("$.price").value(89.90))
            .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void shouldRejectRegisterWhenNameIsBlank() throws Exception {
        mockMvc.perform(post("/products")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "categoryId": 1,
                    "name": "",
                    "price": 89.90,
                    "available": true
                }
                """))
            .andExpect(status().isUnprocessableContent());

        verifyNoInteractions(service);
    }

    @Test
    void shouldList() throws Exception {
        Page<ProductResponse> page = new PageImpl<>(
                List.of(response(1L, true)), PageRequest.of(0, 20), 1);
        when(service.list(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Moqueca"))
                .andExpect(jsonPath("$.page.totalElements").value(1));
    }

    @Test
    void shouldListWithPagination() throws Exception {
        when(service.list(any(Pageable.class))).thenReturn(Page.empty());

        mockMvc.perform(get("/products")
                        .param("page", "2")
                        .param("size", "5")
                        .param("sort", "name,asc"))
                .andExpect(status().isOk());

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(service).list(captor.capture());
        Pageable pageable = captor.getValue();

        assertThat(pageable.getPageNumber()).isEqualTo(2);
        assertThat(pageable.getPageSize()).isEqualTo(5);
        Sort.Order order = pageable.getSort().getOrderFor("name");
        assertThat(order).isNotNull();
        assertThat(order.getDirection()).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void shouldGetProduct() throws Exception {
        when(service.findById(1L)).thenReturn(response(1L, true));

        mockMvc.perform(get("/products/{id}", 1L))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void shouldReturn404WhenProductNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Product not found"))
            .when(service).findById(999L);

        mockMvc.perform(get("/products/{id}", 999L))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.timestamp").exists())
            .andExpect(jsonPath("$.messages[0]").value("Product not found"));
    }

    @Test
    void shouldRejectWhenIdIsNotANumber() throws Exception {
        mockMvc.perform(get("/products/abc"))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    void shouldUpdate() throws Exception {
        when(service.update(eq(1L), any(ProductRequest.class))).thenReturn(response(1L, true));

        mockMvc.perform(put("/products/{id}", 1L)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "categoryId": 1,
                    "name": "Moqueca",
                    "description": "Serve duas pessoas",
                    "price": 89.90,
                    "available": true,
                    "preparationTimeMinutes": 30
                }
                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Moqueca"));
    }

    @Test
    void shouldReturn404WhenUpdatingProductNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Product not found"))
            .when(service).update(eq(999L), any(ProductRequest.class));

        mockMvc.perform(put("/products/{id}", 999L)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "categoryId": 1,
                    "name": "Moqueca",
                    "price": 89.90,
                    "available": true
                }
                """))
            .andExpect(status().isNotFound());
    }

    @Test
    void shouldRejectUpdateWhenPriceIsNegative() throws Exception {
        mockMvc.perform(put("/products/{id}", 1L)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "categoryId": 1,
                    "name": "Moqueca",
                    "description": "Serve duas pessoas",
                    "price": -5,
                    "available": true,
                    "preparationTimeMinutes": 30
                }
                """))
            .andExpect(status().isUnprocessableContent())
            .andExpect(jsonPath("$.error").isNotEmpty());

        verifyNoInteractions(service);
    }

    @Test
    void shouldDisable() throws Exception {
        when(service.disable(1L)).thenReturn(response(1L, false));

        mockMvc.perform(patch("/products/{id}/disable", 1L))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.available").value(false));
    }

    @Test
    void shouldEnable() throws Exception {
        when(service.enable(1L)).thenReturn(response(1L, true));

        mockMvc.perform(patch("/products/{id}/enable", 1L))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    void shouldDeleteProduct() throws Exception {
        mockMvc.perform(delete("/products/{id}", 1L))
            .andExpect(status().isNoContent())
            .andExpect(content().string(""));

        verify(service).delete(1L);
    }

    @Test
    void shouldReturn409WhenProductHasHistory() throws Exception {
        doThrow(new ConflictException(
            "Product Moqueca has already been used. Disable it instead."
        )).when(service).delete(1L);

        mockMvc.perform(delete("/products/{id}", 1L))
            .andExpect(status().isConflict());
    }
}