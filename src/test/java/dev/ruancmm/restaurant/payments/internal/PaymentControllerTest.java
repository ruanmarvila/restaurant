package dev.ruancmm.restaurant.payments.internal;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PaymentController.class)
class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PaymentService service;

    @Test
    void shouldReturn201WhenPaymantIsApproved() throws Exception {
        PaymentResponse resposne = new PaymentResponse(
            1L, new BigDecimal("89.90"), PaymentStatus.APPROVED
        );

        when(service.pay(1L, PaymentMethod.PIX)).thenReturn(resposne);

        mockMvc.perform(post("/orders/{orderId}/payments", 1L)
            .param("method", "PIX"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.amount").value(89.90))
            .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    void shouldReturn402WhenPaymantIsRefused() throws Exception {
        PaymentResponse resposne = new PaymentResponse(
            1L, new BigDecimal("89.90"), PaymentStatus.REFUSED
        );

        when(service.pay(1L, PaymentMethod.PIX)).thenReturn(resposne);

        mockMvc.perform(post("/orders/{orderId}/payments", 1L)
            .param("method", "PIX"))
            .andExpect(status().isPaymentRequired())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.amount").value(89.90))
            .andExpect(jsonPath("$.status").value("REFUSED"));
    }

    @Test
    void shouldReturn400WhenPaymentMethodIsInvalid() throws Exception {
        mockMvc.perform(post("/orders/{orderId}/payments", 1L)
            .param("method", "UNKNOWN"))
            .andExpect(status().isBadRequest());
    }
}
