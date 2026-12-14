package dev.ruancmm.restaurant.orders;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import dev.ruancmm.restaurant.IntegrationTestBase;

@SpringBootTest
@AutoConfigureMockMvc
public class OrderIntegrationTest extends IntegrationTestBase {

    @Autowired
    MockMvc mockMvc;

    @Test
    void shouldOpenOrder() throws Exception {
        long tableId = api.createTable(1);
        api.openOrder(tableId);
    }

    @Test
    void shouldReturn409WhenOpeningSecondOrderOnSameTable() throws Exception {
        long tableId = api.createTable(1);

        api.openOrder(tableId);
        api.postOrder(tableId).andExpect(status().isConflict());
    }

    @Test
    void shouldAddItem() throws Exception {
        long tableId = api.createTable(1);
        long orderId = api.openOrder(tableId);
        long categoryId = api.createCategory("Pratos Principais");
        long productId = api.createProduct(categoryId, "Feijoada", new BigDecimal("39.90"));

        api.addItem(orderId, productId, 2);
    }

    @Test
    void shouldItemKeepOriginalPriceWhenProductItemChanges() throws Exception {
        long tableId = api.createTable(1);
        long orderId = api.openOrder(tableId);
        long categoryId = api.createCategory("Pratos Principais");
        long productId = api.createProduct(categoryId, "Moqueca", new BigDecimal("89.90"));
        api.addItem(orderId, productId, 2);

        api.updateProduct(productId, categoryId, "Moqueca", new BigDecimal("109.90"));

        api.getProduct(productId)
            .andExpect(jsonPath("$.price").value(109.90));

        api.getItem(orderId)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].quantity").value(2))
            .andExpect(jsonPath("$[0].unitPrice").value(89.90));
    }
}
