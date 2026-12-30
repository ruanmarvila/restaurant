package dev.ruancmm.restaurant.payments.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PaymentGatewayTest {

    @Mock
    private PaymentClient client;

    @InjectMocks
    private PaymentGateway gateway;

    @ParameterizedTest
    @CsvSource({"APPROVED,APPROVED", "REFUSED,REFUSED"})
    void shouldTranslatesKnownStatuses(String gatewayStatus, PaymentStatus expected) {
        Payment payment = new Payment(1L, PaymentMethod.PIX, BigDecimal.TEN);
        GatewayRequest request = new GatewayRequest(1L, BigDecimal.TEN, PaymentMethod.PIX.name());
        GatewayResponse response = new GatewayResponse(gatewayStatus, UUID.randomUUID().toString());

        when(client.process(request)).thenReturn(response);
        
        GatewayResult result = gateway.charge(payment);

        assertEquals(PaymentStatus.valueOf(gatewayStatus), result.status());
     }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"UNKNOWN"})
    void shouldRejectWhenStatusIsUnknownOrNull(String status) {
        Payment payment = new Payment(1L, PaymentMethod.PIX, BigDecimal.TEN);
        GatewayRequest request = new GatewayRequest(1L, BigDecimal.TEN, PaymentMethod.PIX.name());
        GatewayResponse response = new GatewayResponse(status, UUID.randomUUID().toString());

        when(client.process(request)).thenReturn(response);

        assertThrows(
            GatewayException.class, 
            () -> gateway.charge(payment)
        );
    }

    @Test
    void shouldRejectWhenClientResponseIsNull() {
        Payment payment = new Payment(1L, PaymentMethod.PIX, BigDecimal.TEN);
        GatewayRequest request = new GatewayRequest(1L, BigDecimal.TEN, PaymentMethod.PIX.name());

        when(client.process(request)).thenReturn(null);

        assertThrows(
            GatewayException.class, 
            () -> gateway.charge(payment)
        );
    }

    @Test
    void should() {
        Payment payment = new Payment(1L, PaymentMethod.PIX, BigDecimal.TEN);
        GatewayRequest request = new GatewayRequest(1L, BigDecimal.TEN, PaymentMethod.PIX.name());

        doThrow(new GatewayException("Payment API call failed"))
            .when(client).process(request);

        assertThrows(
            GatewayException.class, 
            () -> gateway.charge(payment)
        );
    }
}
