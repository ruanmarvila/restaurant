package dev.ruancmm.restaurant.orders.internal;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(KitchenController.class)
class KitchenControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private KitchenService service;

    @Test
    void shouldListPendingItems() throws Exception {
        KitchenItemResponse response = createResponse(
            1L, 10L, "Pizza", OrderItemStatus.PENDING
        );

        when(service.listPendingItems()).thenReturn(List.of(response));

        mockMvc.perform(get("/kitchen/items/pendings"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].itemId").value(1))
            .andExpect(jsonPath("$[0].orderId").value(10))
            .andExpect(jsonPath("$[0].productName").value("Pizza"))
            .andExpect(jsonPath("$[0].status").value("PENDING"));

        verify(service).listPendingItems();
    }

    @Test
    void shouldListInPreparationItems() throws Exception {
        KitchenItemResponse response = createResponse(
            2L, 10L, "Burger", OrderItemStatus.IN_PREPARATION
        );

        when(service.listInPreparationItems()).thenReturn(List.of(response));

        mockMvc.perform(get("/kitchen/items/preparations"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].itemId").value(2))
            .andExpect(jsonPath("$[0].productName").value("Burger"))
            .andExpect(jsonPath("$[0].status").value("IN_PREPARATION"));

        verify(service).listInPreparationItems();
    }

    @Test
    void shouldStartPreparation() throws Exception {
        Long itemId = 1L;

        KitchenItemResponse response = createResponse(
            itemId, 10L, "Pizza", OrderItemStatus.IN_PREPARATION
        );

        when(service.changeStatus(itemId, OrderItemStatus.IN_PREPARATION))
            .thenReturn(response);

        mockMvc.perform(patch("/kitchen/items/{itemId}/start", itemId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.itemId").value(itemId))
            .andExpect(jsonPath("$.status").value("IN_PREPARATION"));

        verify(service).changeStatus(itemId, OrderItemStatus.IN_PREPARATION);
    }

    @Test
    void shouldMarkItemAsReady() throws Exception {
        Long itemId = 1L;

        KitchenItemResponse response = createResponse(
            itemId, 10L, "Pizza", OrderItemStatus.READY
        );

        when(service.changeStatus(itemId, OrderItemStatus.READY))
            .thenReturn(response);

        mockMvc.perform(patch("/kitchen/items/{itemId}/ready", itemId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("READY"));

        verify(service).changeStatus(itemId, OrderItemStatus.READY);
    }

    @Test
    void shouldDeliverItem() throws Exception {
        Long itemId = 1L;

        KitchenItemResponse response = createResponse(
            itemId, 10L, "Pizza", OrderItemStatus.DELIVERED
        );

        when(service.changeStatus(itemId, OrderItemStatus.DELIVERED))
            .thenReturn(response);

        mockMvc.perform(patch("/kitchen/items/{itemId}/deliver", itemId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("DELIVERED"));

        verify(service).changeStatus(itemId, OrderItemStatus.DELIVERED);
    }

    @Test
    void shouldCancelItem() throws Exception {
        Long itemId = 1L;

        KitchenItemResponse response = createResponse(
            itemId, 10L, "Pizza", OrderItemStatus.CANCELED
        );

        when(service.changeStatus(itemId, OrderItemStatus.CANCELED))
            .thenReturn(response);

        mockMvc.perform(patch("/kitchen/items/{itemId}/cancel", itemId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("CANCELED"));

        verify(service).changeStatus(itemId, OrderItemStatus.CANCELED);
    }

    private KitchenItemResponse createResponse(
        Long itemId,
        Long orderId,
        String productName,
        OrderItemStatus status
    ) {
        return new KitchenItemResponse(
            itemId,
            orderId,
            5,
            productName,
            2,
            null,
            new BigDecimal("30.00"),
            status
        );
    }
}
