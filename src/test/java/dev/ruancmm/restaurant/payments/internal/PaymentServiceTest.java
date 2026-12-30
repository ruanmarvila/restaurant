package dev.ruancmm.restaurant.payments.internal;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dev.ruancmm.restaurant.core.ResourceNotFoundException;
import dev.ruancmm.restaurant.orders.BillSummary;
import dev.ruancmm.restaurant.orders.OrderApi;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock
    private PaymentGateway gateway;
    
    @Mock
    private PaymentRecorder recorder;
    
    @Mock
    private OrderApi orderApi;

    @InjectMocks
    private PaymentService service;

    @Test
    void shouldPaySuccessfully() {
        BillSummary bill = new BillSummary(1L, new BigDecimal("90.00"));
        Payment attempt = new Payment(
            1L, PaymentMethod.CREDIT_CARD, new BigDecimal("90.00")).setId(2L);
        GatewayResult result = new GatewayResult(PaymentStatus.APPROVED, UUID.randomUUID().toString());
        PaymentResponse response = new PaymentResponse(
            2L, new BigDecimal("90.00"), PaymentStatus.APPROVED);

        when(orderApi.getPayableBill(1L)).thenReturn(bill);
        when(recorder.registerAttempt(1L, PaymentMethod.CREDIT_CARD, new BigDecimal("90.00")))
            .thenReturn(attempt);
        when(gateway.charge(attempt)).thenReturn(result);
        when(recorder.complete(2L, result)).thenReturn(response);

        PaymentResponse payResult = service.pay(1L, PaymentMethod.CREDIT_CARD);

        assertEquals(2L, payResult.id());
        assertEquals(new BigDecimal("90.00"), payResult.amount());

        verify(orderApi).getPayableBill(1L);
        verify(recorder).registerAttempt(1L, PaymentMethod.CREDIT_CARD, new BigDecimal("90.00"));
        verify(gateway).charge(attempt);
        verify(recorder).complete(2L, result);
    }

    @Test
    void shouldRejectWhenBillIsNotPayable() {
        when(orderApi.getPayableBill(99L))
            .thenThrow(new ResourceNotFoundException("Order not found: 99"));

        assertThatThrownBy(() -> service.pay(99L, PaymentMethod.PIX))
            .isInstanceOf(ResourceNotFoundException.class);

        verifyNoInteractions(recorder, gateway);
    }

    @Test
    void shouldRejectWhenGatewayFails() {
        BillSummary bill = new BillSummary(1L, new BigDecimal("90.00"));
        Payment attempt = new Payment(
            1L, PaymentMethod.PIX, new BigDecimal("90.00")).setId(2L);

        when(orderApi.getPayableBill(1L)).thenReturn(bill);
        when(recorder.registerAttempt(1L, PaymentMethod.PIX, bill.total())).thenReturn(attempt);
        when(gateway.charge(attempt)).thenThrow(new GatewayException("timeout"));

        assertThatThrownBy(() -> service.pay(1L, PaymentMethod.PIX))
            .isInstanceOf(GatewayException.class);

        verify(recorder, never()).complete(any(), any());
    }
}
