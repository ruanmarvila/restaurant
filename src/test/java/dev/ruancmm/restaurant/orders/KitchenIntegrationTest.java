package dev.ruancmm.restaurant.orders;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import dev.ruancmm.restaurant.IntegrationTestBase;

public class KitchenIntegrationTest extends IntegrationTestBase {

    @Test
    void shouldCompleteKitchenItemStatusFlow() throws Exception {
        long orderId = api.openOrder(api.createTable(2));
        long categoryId = api.createCategory("Bebidas");
        long productId = api.createProduct(categoryId, "Suco de Limão", new BigDecimal("12.90"));
        long itemId = api.addItem(orderId, productId, 4);

        api.initPreparation(itemId)
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("IN_PREPARATION"));

        api.toReady(itemId)
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("READY"));
        
        api.toDelivered(itemId)
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("DELIVERED"));
    }

    @Test
    void shouldReturn409WhenItemStatusChangesFromPendingToReady() throws Exception {
        long orderId = api.openOrder(api.createTable(2));
        long categoryId = api.createCategory("Bebidas");
        long productId = api.createProduct(categoryId, "Suco de Maracujá", new BigDecimal("12.90"));
        long itemId = api.addItem(orderId, productId, 4);

        api.toReady(itemId).andExpect(status().isConflict());
    }

    @Test
    void shouldListPendingAndInPreparationItems() throws Exception {
        long orderId = api.openOrder(api.createTable(2));
        long categoryId = api.createCategory("Bebidas");
        long productId = api.createProduct(categoryId, "Suco de Maracujá", new BigDecimal("12.90"));
        long productId2 = api.createProduct(categoryId, "Suco de Laranja", new BigDecimal("12.90"));
        long itemId = api.addItem(orderId, productId, 1);
        api.addItem(orderId, productId2, 3);

        api.initPreparation(itemId)
            .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("IN_PREPARATION"));

        api.listPendingItems().andExpect(jsonPath("$[0].status").value("PENDING"));
        api.listPreparationItems().andExpect(jsonPath("$[0].status").value("IN_PREPARATION"));
    }
}
