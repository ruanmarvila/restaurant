package dev.ruancmm.restaurant;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

public class FullFlowIntegrationTest extends IntegrationTestBase {

    @Test
    void shouldCompleteOrderFlow() throws Exception {
        long orderId = api.openOrder(api.createTable(1));
        long categoryId = api.createCategory("Pratos Principais");
        long productId = api.createProduct(categoryId, "Feijoada", new BigDecimal("32.00"));
        long itemId = api.addItem(orderId, productId, 2);

        api.initPreparation(itemId);
        api.toReady(itemId);
        api.toDelivered(itemId);

        api.closeBill(orderId);
        api.pay(orderId, "PIX");
    }
}
