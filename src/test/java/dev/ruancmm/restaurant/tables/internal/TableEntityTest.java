package dev.ruancmm.restaurant.tables.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

import dev.ruancmm.restaurant.core.ConflictException;

@ExtendWith(MockitoExtension.class)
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
    void shouldRejectReleaseWhenTableIsInactive() {
        table.deactivate();

        ConflictException exception = assertThrows(
            ConflictException.class, 
            table::release
        );

        assertEquals("table 1 cannot change from INACTIVE to FREE", exception.getMessage());
    }

    @Test
    void shouldChangesStatusToInactive() {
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
    void shouldActivateDoesNotFreeAOccupiedTable() {
        table.occupy();
        table.activate();

        ConflictException exception = assertThrows(
            ConflictException.class, 
            table::occupy
        );

        assertEquals("table 1 cannot change from OCCUPIED to OCCUPIED", exception.getMessage());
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
    void shoudlRejectWhenCapacityIsNegativeOrZero(Integer capacity) {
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
}
