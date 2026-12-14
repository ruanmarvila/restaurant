package dev.ruancmm.restaurant.products;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import dev.ruancmm.restaurant.IntegrationTestBase;

public class ProductIntegrationTest extends IntegrationTestBase {

    @Test
    void shouldCreateCategoryAndProduct() throws Exception {
        long categoryId = api.createCategory("Sobremesa");
        api.createProduct(categoryId, "Pudim", new BigDecimal("15.90"));
    }

    @Test
    void shoudlReturn404WhenCategoryNotExists() throws Exception {
        api.postProduct(999L, "Bolinhas de Queijo", new BigDecimal("12.90"))
            .andExpect(status().isNotFound());
    }

    @Test
     void shoudlReturn422WhenPriceIsNegative() throws Exception{
        long categoryId = api.createCategory("Entradas");
        api.postProduct(categoryId, "Bolinhas de Queijo", new BigDecimal("-12.90"))
            .andExpect(status().isUnprocessableContent());
     }
}
