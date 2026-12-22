package dev.ruancmm.restaurant.payments;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import dev.ruancmm.restaurant.IntegrationTestBase;
import dev.ruancmm.restaurant.payments.internal.GatewayResponse;

public class PaymentIntegrationTest extends IntegrationTestBase {

    @Test
    void shouldApprovePayment() throws Exception {
        long orderId = readyToPay();

        api.pay(orderId, "PIX");

        assertEquals("APPROVED", paymentStatus(orderId));
    }

    @Test
    void shouldRefusedPaymentAndKeepOrderOpen() throws Exception {
        when(paymentClient.process(any()))
            .thenReturn(new GatewayResponse("REFUSED", UUID.randomUUID().toString()));

        long orderId = readyToPay();

        api.postPay(orderId, "PIX").andExpect(status().isPaymentRequired());

        api.getOrder(orderId).andExpect(jsonPath("$.status").value("CLOSED"));
    }

    private long readyToPay() throws Exception {
        long orderId = api.openOrder(api.createTable(1));
        long categoryId = api.createCategory("Pratos Principais");
        long productId = api.createProduct(categoryId, "Feijoada", new BigDecimal("32.00"));
        long itemId = api.addItem(orderId, productId, 2);
        api.initPreparation(itemId);
        api.toReady(itemId);
        api.toDelivered(itemId);
        api.closeBill(orderId);
        return orderId;
    }

    private String paymentStatus(long orderId) {
        return jdbc.queryForObject(
            "SELECT status FROM payments WHERE order_id = ?", String.class, orderId);
    }
}
