package dev.ruancmm.restaurant.orders.internal;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(BillClosingController.class)
class BillClosingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BillClosingService service;

    @Test
    void shouldCloseBill() throws Exception {
        BillClosingRequest request = new BillClosingRequest(
            new BigDecimal("10.00"),
            new BigDecimal("5.00")
        );

        BillClosingResponse response = new BillClosingResponse(1L, 1L, 2, new BigDecimal("50.00"),    new BigDecimal("10.00"), new BigDecimal("5.00"), new BigDecimal("55.00"), Instant.now());

        when(service.closeBill(1L, request)).thenReturn(response);

        mockMvc.perform(post("/order/{orderId}/closing", 1L)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "serviceFee": 10.00,
                    "discount": 5.00
                }
                """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.orderId").value(1))
            .andExpect(jsonPath("$.tableNumber").value(2))
            .andExpect(jsonPath("$.subtotal").value(50))
            .andExpect(jsonPath("$.serviceFee").value(10))
            .andExpect(jsonPath("$.discount").value(5))
            .andExpect(jsonPath("$.total").value(55));

        verify(service).closeBill(1L, request);
    }

    @Test
    void shouldGetClosedBill() throws Exception {
        BillClosingResponse response = new BillClosingResponse(1L, 1L, 2, new BigDecimal("50.00"),    new BigDecimal("10.00"), new BigDecimal("5.00"), new BigDecimal("55.00"), Instant.now());

        when(service.getByOrderId(1L)).thenReturn(response);

        mockMvc.perform(get("/order/{orderId}/closing", 1L))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.orderId").value(1))
            .andExpect(jsonPath("$.tableNumber").value(2))
            .andExpect(jsonPath("$.subtotal").value(50))
            .andExpect(jsonPath("$.serviceFee").value(10))
            .andExpect(jsonPath("$.discount").value(5))
            .andExpect(jsonPath("$.total").value(55));

        verify(service).getByOrderId(1L);
    }

    @Test
    void shouldReturn422WhenInvalidClosingRequest() throws Exception {
        mockMvc.perform(post("/order/{orderId}/closing", 1L)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "serviceFee": -10.00,
                    "discount": 5.00
                }
                """))
            .andExpect(status().isUnprocessableContent());

        verifyNoInteractions(service);
    }
}
