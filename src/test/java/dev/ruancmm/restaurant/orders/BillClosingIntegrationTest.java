package dev.ruancmm.restaurant.orders;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import dev.ruancmm.restaurant.IntegrationTestBase;

public class BillClosingIntegrationTest extends IntegrationTestBase {

    @Test
    void shouldIgnoreCanceledsItems() throws Exception {
        long orderId = api.openOrder(api.createTable(1));
        long categoryId = api.createCategory("Pratos Principais");
        long pratoA = api.createProduct(categoryId, "Prato A", new BigDecimal("10.00"));
        long pratoB = api.createProduct(categoryId, "Prato B", new BigDecimal("5.50"));
        long pratoC = api.createProduct(categoryId, "Prato C", new BigDecimal("8.00"));

        addItemToDelivered(orderId, pratoA, 2);
        addItemToDelivered(orderId, pratoB, 1);
        long canceledItemId = api.addItem(orderId, pratoC, 3);

        api.toCanceled(canceledItemId).andExpect(status().isOk());

        api.postCloseBill(orderId)
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.subtotal").value(25.50));
    }

    @Test
    void shouldReturn409WhenOrderHavePendingItems() throws Exception {
        long orderId = api.openOrder(api.createTable(1));
        long categoryId = api.createCategory("Pratos Principais");
        long pratoA = api.createProduct(categoryId, "Prato A", new BigDecimal("10.00"));
        long pratoB = api.createProduct(categoryId, "Prato B", new BigDecimal("5.50"));

        addItemToDelivered(orderId, pratoA, 2);
        addItemToDelivered(orderId, pratoB, 1);

        api.postCloseBill(orderId)
            .andExpect(status().isConflict());
    }

    @Test
    void shouldReturn409WhenOrderHaveReadyItemsNotDelivered() throws Exception {
        long orderId = api.openOrder(api.createTable(1));
        long categoryId = api.createCategory("Pratos Principais");
        long prato = api.createProduct(categoryId, "Prato", new BigDecimal("40.00"));

        long itemId = api.addItem(orderId, prato, 2);
        api.initPreparation(itemId);
        api.toReady(itemId);

        api.postCloseBill(orderId)
            .andExpect(status().isConflict());
    }
    
    @Test
    void shouldCloseBill() throws Exception {
        long orderId = api.openOrder(api.createTable(1));
        long categoryId = api.createCategory("Pratos Principais");
        long pratoA = api.createProduct(categoryId, "Prato A", new BigDecimal("45.00"));
        long pratoB = api.createProduct(categoryId, "Prato B", new BigDecimal("89.00"));

        addItemToDelivered(orderId, pratoA, 1);
        addItemToDelivered(orderId, pratoB, 1);

        api.closeBill(orderId);
    }

    @Test
    void shouldReturn409WhenOrdersWithoutItems() throws Exception {
        long orderId = api.openOrder(api.createTable(1));

        api.postCloseBill(orderId)
            .andExpect(status().isConflict());
    }

    private void addItemToDelivered(long orderId, long productId, int quantity) throws Exception {
        long itemId = api.addItem(orderId, productId, quantity);
        api.initPreparation(itemId);
        api.toReady(itemId);
        api.toDelivered(itemId);
    }
}
