package dev.ruancmm.restaurant.orders.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dev.ruancmm.restaurant.core.ConflictException;
import dev.ruancmm.restaurant.orders.BillSummary;

@ExtendWith(MockitoExtension.class)
class OrderFacadeTest {

    @Mock
    private OrderService orderService;

    @Mock
    private BillClosingService billService;

    @InjectMocks
    private OrderFacade orderFacade;

    @Test
    void shouldGetPayableBill() {
        Long orderId = 1L;
        BillSummary expected = new BillSummary(orderId, new BigDecimal("55.00"));

        when(billService.getPayable(orderId)).thenReturn(expected);

        BillSummary result = orderFacade.getPayableBill(orderId);

        assertEquals(expected, result);
        verify(billService).getPayable(orderId);
        verifyNoInteractions(orderService);
    }

    @Test
    void shouldMarkOrderAsPaid() {
        Long orderId = 1L;

        orderFacade.markPaid(orderId);

        verify(orderService).markPaid(orderId);
        verifyNoInteractions(billService);
    }

    @Test
    void shouldPropagateExceptionWhenMarkingOrderAsPaidFails() {
        Long orderId = 1L;

        doThrow(new ConflictException("Bill is not closed"))
            .when(orderService).markPaid(orderId);

        assertThrows(
            ConflictException.class,
            () -> orderFacade.markPaid(orderId)
        );

        verify(orderService).markPaid(orderId);
        verifyNoInteractions(billService);
    }
}
