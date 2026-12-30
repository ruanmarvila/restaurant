package dev.ruancmm.restaurant.orders.internal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService service;

    @Test
    void shouldOpenOrder() throws Exception {
        OrderRequest request = new OrderRequest(1L, "No onions");

        OrderResponse response = new OrderResponse(
            10L, 1L, 5, Instant.now(), null, OrderStatus.OPEN, "No onions"
        );

        when(service.open(request)).thenReturn(response);

        mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "tableId": 1,
                        "description": "No onions" 
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(10))
            .andExpect(jsonPath("$.tableId").value(1))
            .andExpect(jsonPath("$.status").value("OPEN"));

        verify(service).open(request);
    }

    @Test
    void shouldReturn422WhenOrderHasInvalidTableId() throws Exception {
        mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "tableId": 0,
                        "description": "No onions"
                    }
                    """))
            .andExpect(status().isUnprocessableContent());

        verifyNoInteractions(service);
    }

    @Test
    void shouldListOrders() throws Exception {
        Pageable pageable = PageRequest.of(0, 10);

        OrderResponse response = new OrderResponse(
            10L, 1L, 5, Instant.now(), null, OrderStatus.OPEN, null
        );

        when(service.list(any(Pageable.class)))
            .thenReturn(new PageImpl<>(List.of(response), pageable, 1));

        mockMvc.perform(get("/orders")
                .param("page", "0")
                .param("size", "10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.content[0].id").value(10))
            .andExpect(jsonPath("$.content[0].tableId").value(1));

        verify(service).list(any(Pageable.class));
    }

    @Test
    void shouldGetOrderById() throws Exception {
        OrderResponse response = new OrderResponse(
            10L, 1L, 5, Instant.now(), null, OrderStatus.OPEN, null
        );

        when(service.getById(10L)).thenReturn(response);

        mockMvc.perform(get("/orders/{id}", 10L))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(10))
            .andExpect(jsonPath("$.tableId").value(1))
            .andExpect(jsonPath("$.status").value("OPEN"));

        verify(service).getById(10L);
    }

    @Test
    void shouldAddItemToOrder() throws Exception {
        OrderItemRequest request = new OrderItemRequest(
            100L, 2, "Without cheese"
        );

        OrderItemResponse response = new OrderItemResponse(
            20L, 10L, 100L, "Pizza",
            2, new BigDecimal("30.00"), new BigDecimal("60.00"),
            "Without cheese", OrderItemStatus.PENDING
        );

        when(service.addItem(10L, request)).thenReturn(response);

        mockMvc.perform(post("/orders/{orderId}/items", 10L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "productId": 100,
                        "quantity": 2,
                        "observation": "Without cheese"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(20))
            .andExpect(jsonPath("$.orderId").value(10))
            .andExpect(jsonPath("$.productId").value(100))
            .andExpect(jsonPath("$.quantity").value(2))
            .andExpect(jsonPath("$.status").value("PENDING"));

        verify(service).addItem(10L, request);
    }

    @Test
    void shouldReturn422WhenItemHasInvalidQuantity() throws Exception {
        mockMvc.perform(post("/orders/{orderId}/items", 10L)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "productId": 100,
                        "quantity": 0,
                        "observation": null
                    }
                    """))
            .andExpect(status().isUnprocessableContent());

        verifyNoInteractions(service);
    }

    @Test
    void shouldListOrderItems() throws Exception {
        OrderItemResponse response = new OrderItemResponse(
            20L, 10L, 100L, "Pizza",
            2, new BigDecimal("30.00"), new BigDecimal("60.00"),
            null, OrderItemStatus.PENDING
        );

        when(service.listItems(10L)).thenReturn(List.of(response));

        mockMvc.perform(get("/orders/{orderId}/items", 10L))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(20))
            .andExpect(jsonPath("$[0].orderId").value(10))
            .andExpect(jsonPath("$[0].productName").value("Pizza"))
            .andExpect(jsonPath("$[0].quantity").value(2));

        verify(service).listItems(10L);
    }
}