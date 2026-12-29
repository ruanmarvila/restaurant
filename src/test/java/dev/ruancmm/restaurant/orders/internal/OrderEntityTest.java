package dev.ruancmm.restaurant.orders.internal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import dev.ruancmm.restaurant.core.ConflictException;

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
        Instant now = Instant.now();

        order.close(now);

        assertAll(
            () -> assertEquals(OrderStatus.CLOSED, order.getStatus()),
            () -> assertEquals(now, order.getClosedAt())
        );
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
    void shouldRejectPaymentWhenOrderIsOpen() {
        ConflictException exception = assertThrows(
            ConflictException.class,
            () -> order.markPaid()
        );

        assertEquals(
            "bill is not closed or was already paid",
            exception.getMessage()
        );
    }

    @Test
    void shouldRejectPaymentWhenOrderIsAlreadyPaid() {
        order.close(Instant.now());
        order.markPaid();

        ConflictException exception = assertThrows(
            ConflictException.class,
            () -> order.markPaid()
        );

        assertEquals(
            "bill is not closed or was already paid",
            exception.getMessage()
        );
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
