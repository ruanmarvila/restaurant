package dev.ruancmm.restaurant.tables.internal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import dev.ruancmm.restaurant.core.ConflictException;
import dev.ruancmm.restaurant.tables.TableSummary;

class TableEntityTest {

    private RestaurantTable table;

    @BeforeEach
    void setUp() {
        table = new RestaurantTable(1, null, 4);
    }

    @Test
    void shouldInitStatusWithDefaultValue() {
        assertEquals(TableStatus.FREE, table.getStatus());
    }

    @Test
    void shouldChangeStatusToOccupied() {
        table.occupy();

        assertEquals(TableStatus.OCCUPIED, table.getStatus());
    }

    @Test
    void shouldRejectOccupyWhenStatusIsAlreadyOccupied() {
        table.occupy();

        ConflictException exception = assertThrows(
            ConflictException.class,
            table::occupy
        );

        assertEquals("table 1 cannot change from OCCUPIED to OCCUPIED", exception.getMessage());
    }

    @Test
    void shouldChangeStatusToFree() {
        table.occupy();
        table.release();

        assertEquals(TableStatus.FREE, table.getStatus());
    }

    @Test
    void shouldReleaseDoesNothingWhenTableIsAlreadyFree() {
        table.release();

        assertEquals(TableStatus.FREE, table.getStatus());
    }

    @Test
    void shouldRejectReleaseWhenTableIsInactive() {
        table.deactivate();

        ConflictException exception = assertThrows(
            ConflictException.class, 
            table::release
        );

        assertEquals("table 1 cannot change from INACTIVE to FREE", exception.getMessage());
    }

    @Test
    void shouldChangeStatusToInactive() {
        table.deactivate();

        assertEquals(TableStatus.INACTIVE, table.getStatus());
    }

    @Test
    void shouldDeactivateIsIdempotent() {
        table.deactivate();
        table.deactivate();

        assertEquals(TableStatus.INACTIVE, table.getStatus());
    }

    @Test
    void shouldRejectDeactivateWhenStatusIsNotFree() {
        table.occupy();

        ConflictException exception = assertThrows(
            ConflictException.class,
            table::deactivate
        );

        assertEquals("table 1 cannot change from OCCUPIED to INACTIVE", exception.getMessage());
    }

    @Test
    void shouldNotChangeStatusWhenActivatingAnOccupiedTable() {
        table.occupy();

        table.activate();

        assertEquals(TableStatus.OCCUPIED, table.getStatus());
    }

    @Test
    void shouldActivateInactiveTable() {
        table.deactivate();

        table.activate();

        assertEquals(TableStatus.FREE, table.getStatus());
    }

    @Test
    void shouldActivateDoesNothingWhenTableIsAlreadyFree() {
        table.activate();

        assertEquals(TableStatus.FREE, table.getStatus());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {0, -1})
    void shouldRejectWhenNumberIsInvalid(Integer number) {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new RestaurantTable(number, null, 4)
        );

        assertEquals("number must be positive", exception.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void shouldRejectWhenCapacityIsNegativeOrZero(Integer capacity) {
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> new RestaurantTable(1, null, capacity)
        );

        assertEquals("capacity must be positive", exception.getMessage());
    }

    @Test
    void shouldUseDefaultValueWhenCapacityIsNull() {
        RestaurantTable table = new RestaurantTable(1, null, null);

        assertEquals(4, table.getCapacity());
    }

    @Test
    void shouldUpdateTableSuccessfully() {
        table.update(2, "Near the window", 6);

        assertAll(
            () -> assertEquals(2, table.getNumber()),
            () -> assertEquals("Near the window", table.getDescription()),
            () -> assertEquals(6, table.getCapacity())
        );
    }

    @Test
    void shouldUseDefaultCapacityWhenUpdatingWithNull() {
        table.update(2, "Near the window", null);

        assertEquals(4, table.getCapacity());
    }

    @Test
    void shouldNotUpdateWhenCapacityIsInvalid() {
        assertThrows(
            IllegalArgumentException.class,
            () -> table.update(2, "New description", -1)
        );

        assertAll(
            () -> assertEquals(1, table.getNumber()),
            () -> assertNull(table.getDescription()),
            () -> assertEquals(4, table.getCapacity())
        );
    }

    @Test
    void shouldAllowDeletionWhenTableIsFree() {
        assertDoesNotThrow(table::requireDeletable);
    }

    @Test
    void shouldRejectDeletionWhenTableIsOccupied() {
        table.occupy();

        ConflictException exception = assertThrows(
            ConflictException.class,
            table::requireDeletable
        );

        assertEquals("table 1 is in use", exception.getMessage());
    }

    @Test
    void shouldConvertToTableSummary() {
        table.setId(10L);

        TableSummary summary = table.toSummary();

        assertAll(
            () -> assertEquals(10L, summary.id()),
            () -> assertEquals(1, summary.number()),
            () -> assertNull(summary.description()),
            () -> assertEquals(4, summary.capacity())
        );
    }
}
