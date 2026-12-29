package dev.ruancmm.restaurant.orders.internal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import dev.ruancmm.restaurant.core.ConflictException;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class OrderItemEntityTest {

    private final Order order = new Order(1L, null, null);

    private OrderItem createOrderItem() {
        return new OrderItem(order, 1L, 2, new BigDecimal("15.50"), "Sem cebola");
    }

    @Test
    void shouldStartWithPendingStatus() {
        OrderItem item = createOrderItem();

        assertEquals(OrderItemStatus.PENDING, item.getStatus());
    }

    @Test
    void shouldRejectNullOrder() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new OrderItem(null, 1L, 2, new BigDecimal("15.50"), null)
        );
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -1L})
    void shouldRejectInvalidProductId(Long productId) {
        assertThrows(
            IllegalArgumentException.class, 
            () -> new OrderItem(order, productId, 2, new BigDecimal("15.50"), null)
        );
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {0, -1})
    void shouldRejectInvalidQuantity(Integer quantity) {
        assertThrows(
            IllegalArgumentException.class, 
            () -> new OrderItem(order, 1L, quantity, new BigDecimal("15.50"), null)
        );
    }

    @Test
    void shouldRejectNullUnitPrice() {
        assertThrows(
            IllegalArgumentException.class, 
            () -> new OrderItem(order, 1L, 2, null, null)
        );
    }

    @Test
    void shouldRejectNegativeUnitPrice() {
        assertThrows(
            IllegalArgumentException.class, 
            () -> new OrderItem(order, 1L, 2, new BigDecimal("-0.01"), null)
        );
    }

    @Test
    void shouldAcceptZeroUnitPrice() {
        OrderItem item = new OrderItem(order, 1L, 2, BigDecimal.ZERO, null);

        assertEquals(BigDecimal.ZERO, item.getUnitPrice());
    }

    @Test
    void shouldCreateOrderItemWithExpectedValues() {
        OrderItem item = createOrderItem();

        assertEquals(order, item.getOrder());
        assertEquals(1L, item.getProductId());
        assertEquals(2, item.getQuantity());
        assertEquals(new BigDecimal("15.50"), item.getUnitPrice());
        assertEquals("Sem cebola", item.getObservation());
        assertEquals(OrderItemStatus.PENDING, item.getStatus());
    }

    @Test
    void shouldStartPreparation() {
        OrderItem item = createOrderItem();
        Instant now = Instant.now();

        item.changeStatus(OrderItemStatus.IN_PREPARATION, now);

        assertEquals(OrderItemStatus.IN_PREPARATION, item.getStatus());
        assertEquals(now, item.getPreparationStartedAt());
        assertNull(item.getReadyAt());
        assertNull(item.getDeliveredAt());
    }

    @Test
    void shouldMarkItemAsReady() {
        OrderItem item = createOrderItem();
        Instant startedAt = Instant.parse("2026-12-29T12:00:00Z");
        Instant readyAt = Instant.parse("2026-12-29T12:15:00Z");

        item.changeStatus(OrderItemStatus.IN_PREPARATION, startedAt);
        item.changeStatus(OrderItemStatus.READY, readyAt);

        assertEquals(OrderItemStatus.READY, item.getStatus());
        assertEquals(startedAt, item.getPreparationStartedAt());
        assertEquals(readyAt, item.getReadyAt());
        assertNull(item.getDeliveredAt());
    }

    @Test
    void shouldMarkItemAsDelivered() {
        OrderItem item = createOrderItem();
        Instant startedAt = Instant.parse("2026-12-29T12:00:00Z");
        Instant readyAt = Instant.parse("2026-12-29T12:15:00Z");
        Instant deliveredAt = Instant.parse("2026-12-29T12:20:00Z");

        item.changeStatus(OrderItemStatus.IN_PREPARATION, startedAt);
        item.changeStatus(OrderItemStatus.READY, readyAt);
        item.changeStatus(OrderItemStatus.DELIVERED, deliveredAt);

        assertEquals(OrderItemStatus.DELIVERED, item.getStatus());
        assertEquals(startedAt, item.getPreparationStartedAt());
        assertEquals(readyAt, item.getReadyAt());
        assertEquals(deliveredAt, item.getDeliveredAt());
    }

    @Test
    void shouldRejectInvalidStatusTransition() {
        OrderItem item = createOrderItem();

        assertThrows(
            ConflictException.class, 
            () -> item.changeStatus(OrderItemStatus.READY, Instant.now())
        );

        assertEquals(OrderItemStatus.PENDING, item.getStatus());
        assertNull(item.getPreparationStartedAt());
        assertNull(item.getReadyAt());
        assertNull(item.getDeliveredAt());
    }

    @Test
    void shouldCalculateMinutesInPreparation() {
        OrderItem item = createOrderItem();
        Instant startedAt = Instant.parse("2026-12-29T12:00:00Z");
        Instant now = Instant.parse("2026-12-29T12:15:00Z");

        item.changeStatus(OrderItemStatus.IN_PREPARATION, startedAt);

        assertEquals(15, item.minutesInPreparation(now));
    }

    @Test
    void shouldNotBeDelayedWhenWithinExpectedTime() {
        OrderItem item = createOrderItem();
        Instant startedAt = Instant.parse("2026-12-29T12:00:00Z");

        item.changeStatus(OrderItemStatus.IN_PREPARATION, startedAt);

        assertFalse(item.isDelayed(15, Instant.parse("2026-12-29T12:14:00Z")));
    }

    @Test
    void shouldNotBeDelayedWhenExactlyAtExpectedTime() {
        OrderItem item = createOrderItem();
        Instant startedAt = Instant.parse("2026-12-29T12:00:00Z");

        item.changeStatus(OrderItemStatus.IN_PREPARATION, startedAt);

        assertFalse(item.isDelayed(15, Instant.parse("2026-12-29T12:15:00Z")));
    }

    @Test
    void shouldBeDelayedWhenExpectedTimeIsExceeded() {
        OrderItem item = createOrderItem();
        Instant startedAt = Instant.parse("2026-12-29T12:00:00Z");

        item.changeStatus(OrderItemStatus.IN_PREPARATION, startedAt);

        assertTrue(item.isDelayed(15, Instant.parse("2026-12-29T12:16:00Z")));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {-1, -10})
    void shouldNotBeDelayedWhenExpectedTimeIsInvalid(Integer expectedMinutes) {
        OrderItem item = createOrderItem();

        assertFalse(item.isDelayed(expectedMinutes, Instant.parse("2026-12-29T12:16:00Z")));
    }
}
