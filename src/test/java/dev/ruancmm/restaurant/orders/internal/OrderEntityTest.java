package dev.ruancmm.restaurant.orders.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

import dev.ruancmm.restaurant.core.ConflictException;

@ExtendWith(MockitoExtension.class)
class OrderEntityTest {

    private Order order;

    @BeforeEach
    void setUp() {
        order = new Order(1L, null, null);
    }

    @Test
    void shouldUseDefaultValueWhenStatusIsNull() {
        assertEquals(OrderStatus.OPEN, order.getStatus());
    }

    @Test
    void shouldCloseOrder() {
        order.close(Instant.now());

        assertEquals(OrderStatus.CLOSED, order.getStatus());
    }

    @Test
    void shouldRejectCloseWhenOrderIsNotOpen() {
        order.close(Instant.now());
        
        ConflictException exception = assertThrows(
            ConflictException.class, 
            () -> order.close(Instant.now())
        );

        assertEquals("order is not open", exception.getMessage());
    }

    @Test
    void shouldMarkPaid() {
        order.close(Instant.now());
        order.markPaid();

        assertEquals(OrderStatus.PAID, order.getStatus());
    }

    @Test
    void shouldRejectWhenStatusNotTransitionToPaid() {
        ConflictException notClosed = assertThrows(
            ConflictException.class,
            () -> order.markPaid()
        );

        order.close(Instant.now());
        order.markPaid();

        ConflictException alreadyPaid = assertThrows(
            ConflictException.class,
            () -> order.markPaid()
        );

        assertEquals("bill is not closed or was already paid", notClosed.getMessage());
        assertEquals("bill is not closed or was already paid", alreadyPaid.getMessage());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {-1L, 0L})
    void shouldRejectWhenTableIdIsNotPositive(Long tableId) {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class, 
            () -> new Order(tableId, null, null)
        );

        assertEquals("table id must be positive", exception.getMessage());
    }
}
