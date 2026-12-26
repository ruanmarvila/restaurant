package dev.ruancmm.restaurant.products.internal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import dev.ruancmm.restaurant.core.ConflictException;
import dev.ruancmm.restaurant.core.ResourceNotFoundException;

@WebMvcTest(ProductCategoryController.class)
class CategoryControllerTest {

    @MockitoBean
    private ProductCategoryService service;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldRegisterCategory() throws Exception {
        var response = new ProductCategoryResponse(1L, "A", true);

        when(service.register(any(ProductCategoryRequest.class))).thenReturn(response);

        mockMvc.perform(post("/products/categories")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "name": "A",
                    "active": true
                }
                """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.active").value(true));

        verify(service).register(any(ProductCategoryRequest.class));
    }

    @Test
    void shouldReturn409WhenNameIsAlreadyInUse() throws Exception {
        doThrow(new ConflictException("Category name already exists: Bebidas"))
            .when(service).register(any(ProductCategoryRequest.class));

        mockMvc.perform(post("/products/categories")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "name": "A",
                    "active": true
                }
                """))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.messages[0]").value("Category name already exists: Bebidas"));

        verify(service).register(any(ProductCategoryRequest.class));
    }

    @Test
    void shouldListAllCategories() throws Exception {
        List<ProductCategoryResponse> response = List.of(
            new ProductCategoryResponse(1L, "A", false),
            new ProductCategoryResponse(2L, "B", true),
            new ProductCategoryResponse(3L, "C", true)
        );

        when(service.list()).thenReturn(response);

        mockMvc.perform(get("/products/categories"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[1].name").value("B"));

        verify(service).list();
    }

    @Test
    void shouldGetCategoryById() throws Exception {
        var response = new ProductCategoryResponse(1L, "A", false);

        when(service.getById(anyLong())).thenReturn(response);

        mockMvc.perform(get("/products/categories/{id}", 1L))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.name").value("A"));

        verify(service).getById(anyLong());
    }

    @Test
    void shouldReturn404WhenCategoryNotFound() throws Exception {
        doThrow(new ResourceNotFoundException("Category not found"))
            .when(service).getById(anyLong());

        mockMvc.perform(get("/products/categories/{id}", 999L))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.messages[0]").value("Category not found"));

        verify(service).getById(anyLong());
    }

    @Test
    void shouldUpdateCategory() throws Exception {
        var response = new ProductCategoryResponse(1L, "B", false);

        when(service.update(anyLong(), any(ProductCategoryRequest.class))).thenReturn(response);

        mockMvc.perform(put("/products/categories/{id}", 1L)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "name": "B",
                    "active": false
                }
                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.active").value("false"));

        verify(service).update(anyLong(), any(ProductCategoryRequest.class));
    }

    @Test
    void shouldDeactivateCategory() throws Exception {
        mockMvc.perform(patch("/products/categories/{id}/deactivate", 1L))
            .andExpect(status().isOk());

        verify(service).deactivate(anyLong());
    }

    @Test
    void shouldActivateCategory() throws Exception {
        mockMvc.perform(patch("/products/categories/{id}/activate", 1L))
            .andExpect(status().isOk());

        verify(service).activate(anyLong());
    }

    @Test
    void shouldDeleteCategory() throws Exception {
        mockMvc.perform(delete("/products/categories/{id}", 1L))
            .andExpect(status().isNoContent());

        verify(service).delete(anyLong());
    }
}