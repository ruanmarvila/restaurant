package dev.ruancmm.restaurant.payments;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import dev.ruancmm.restaurant.IntegrationTestBase;

public class BillClosingIntegrationTest extends IntegrationTestBase {

    @Test
    void should() throws Exception {
        long orderId = api.openOrder(api.createTable(1));
        long categoryId = api.createCategory("Pratos Principais");
        long pratoA = api.createProduct(categoryId, "Prato A", new BigDecimal("10.00"));
        long pratoB = api.createProduct(categoryId, "Prato B", new BigDecimal("5.50"));
        long pratoC = api.createProduct(categoryId, "Prato C", new BigDecimal("8.00"));

        api.addItem(orderId, pratoA, 2);
        api.addItem(orderId, pratoB, 1);
        long canceledItemId = api.addItem(orderId, pratoC, 3);

        api.toCanceled(canceledItemId).andExpect(status().isOk());

        api.postCloseBill(orderId)
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.subtotal").value(25.50));
    }
}
