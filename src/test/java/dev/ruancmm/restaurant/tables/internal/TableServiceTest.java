package dev.ruancmm.restaurant.tables.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dev.ruancmm.restaurant.core.ConflictException;

@ExtendWith(MockitoExtension.class)
class TableServiceTest {

    @Mock
    private RestaurantTableRepository repository;

    @InjectMocks
    private TableService service;

    @Test
    void shouldCreateTable() {
        TableRequest request = new TableRequest(1, null, null);
        RestaurantTable table = new RestaurantTable(1, null, null);
        table.setId(1L);

        when(repository.existsByNumber(request.number()))
            .thenReturn(false);

        when(repository.save(any(RestaurantTable.class)))
            .thenReturn(table);

        TableResponse result = service.create(request);

        assertEquals(TableResponse.fromEntity(table), result);
        assertEquals(4, result.capacity());

        verify(repository).save(any(RestaurantTable.class));
    }

    @Test
    void shouldRejectWhenNumberAlreadyInUse() {
        TableRequest request = new TableRequest(1, null, null);

        when(repository.existsByNumber(request.number()))
            .thenReturn(true);

        assertThrows(
          ConflictException.class,
          () -> service.create(request)
        );
    }
}