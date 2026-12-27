package dev.ruancmm.restaurant.tables.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;

import dev.ruancmm.restaurant.core.ConflictException;
import dev.ruancmm.restaurant.core.ResourceNotFoundException;
import dev.ruancmm.restaurant.tables.TableSummary;

@ExtendWith(MockitoExtension.class)
class TableServiceTest {

    @Mock
    private RestaurantTableRepository repository;

    @InjectMocks
    private TableService service;

    @Test
    void shouldCreateTable() {
        TableRequest request = new TableRequest(1, null, null);
        RestaurantTable table = new RestaurantTable(1, null, null).setId(1L);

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
    void shouldRejectCreateWhenNumberIsAlreadyInUse() {
        TableRequest request = new TableRequest(1, null, null);

        when(repository.existsByNumber(request.number()))
            .thenReturn(true);

        assertThrows(
          ConflictException.class,
          () -> service.create(request)
        );
    }

    @Test
    void shouldListAllTables() {
        RestaurantTable table1 = new RestaurantTable(1, null, 2);
        RestaurantTable table2 = new RestaurantTable(2, null, 4);
        RestaurantTable table3 = new RestaurantTable(3, null, 2);
        List<RestaurantTable> tables = List.of(table1, table2, table3);

        when(repository.findAll(any(Sort.class)))
            .thenReturn(tables);

        List<TableResponse> result = service.findAll();

        assertEquals(tables.stream().map(TableResponse::fromEntity).toList(), result);
        assertEquals(3, result.size());

        verify(repository).findAll(any(Sort.class));
    }

    @Test
    void shouldReturnAnEmptyList() {
        List<RestaurantTable> tables = List.of();

        when(repository.findAll(any(Sort.class)))
            .thenReturn(tables);

        List<TableResponse> result = service.findAll();

        assertEquals(tables.stream().map(TableResponse::fromEntity).toList(), result);
        assertTrue(result.isEmpty());

        verify(repository).findAll(any(Sort.class));
    }

    @Test
    void shouldFindById() {
        RestaurantTable table = new RestaurantTable(1, null, null).setId(3L);

        when(repository.findById(anyLong()))
            .thenReturn(Optional.of(table));

        TableResponse result = service.findById(3L);

        assertEquals(TableResponse.fromEntity(table), result);

        verify(repository).findById(anyLong());
    }

    @Test
    void shouldRejectWhenTableIsNotFound() {
        when(repository.findById(anyLong()))
            .thenReturn(Optional.empty());

        assertThrows(
            ResourceNotFoundException.class,
            () -> service.findById(999L)
        );
    }

    @Test
    void shouldUpdateTable() {
        TableRequest request = new TableRequest(6, "Test table", 4);
        RestaurantTable table = new RestaurantTable(5, null, 2).setId(10L);

        when(repository.findById(anyLong()))
            .thenReturn(Optional.of(table));

        when(repository.existsByNumberAndIdNot(anyInt(), anyLong())).thenReturn(false);

        TableResponse result = service.update(10L, request);

        assertEquals(new TableResponse(10L, 6, "Test table", 4, TableStatus.FREE), result);

        verify(repository).findById(anyLong());
        verify(repository).existsByNumberAndIdNot(anyInt(), anyLong());
    }

    @Test
    void shouldUpdateTableWhenNumberNotChanges() {
        TableRequest request = new TableRequest(5, "Test table", 4);
        RestaurantTable table = new RestaurantTable(5, null, 2).setId(10L);

        when(repository.findById(anyLong()))
            .thenReturn(Optional.of(table));

        when(repository.existsByNumberAndIdNot(anyInt(), anyLong())).thenReturn(false);

        TableResponse result = service.update(10L, request);

        assertEquals(new TableResponse(10L, 5, "Test table", 4, TableStatus.FREE), result);

        verify(repository).findById(anyLong());
        verify(repository).existsByNumberAndIdNot(anyInt(), anyLong());
    }

    @Test
    void shouldRejectUpdateWhenNumberExistsInAnotherTable() {
        TableRequest request = new TableRequest(6, "Test table", 4);
        RestaurantTable table = new RestaurantTable(5, null, 2).setId(10L);

        when(repository.findById(anyLong()))
            .thenReturn(Optional.of(table));

        when(repository.existsByNumberAndIdNot(anyInt(), anyLong())).thenReturn(true);

        assertThrows(
            ConflictException.class, 
            () -> service.update(10L, request)
        );
    }

    @Test
    void shouldGetById() {
        RestaurantTable table = new RestaurantTable(1, null, null).setId(3L);

        when(repository.findById(anyLong()))
            .thenReturn(Optional.of(table));

        TableSummary result = service.getById(3L);

        assertEquals(table.toSummary(), result);

        verify(repository).findById(anyLong());
    }

    @Test
    void shouldListAllTablesByIds() {
        RestaurantTable table1 = new RestaurantTable(1, null, 2).setId(1L);
        RestaurantTable table2 = new RestaurantTable(2, null, 4).setId(4L);
        RestaurantTable table3 = new RestaurantTable(3, null, 2).setId(8L);
        List<RestaurantTable> tables = List.of(table1, table2, table3);

        when(repository.findAllById(anyCollection()))
            .thenReturn(tables);

        Map<Long, TableSummary> result = service.findAllByIds(anyCollection());

        assertEquals(tables.stream().map(RestaurantTable::toSummary).collect(Collectors.toMap(TableSummary::id, Function.identity())), result);
        assertEquals(3, result.size());

        verify(repository).findAllById(anyCollection());
    }

    @Test
    void shouldOccupyTable() {
        RestaurantTable table = new RestaurantTable(1, null, null);

        when(repository.findById(anyLong()))
            .thenReturn(Optional.of(table));

        service.occupy(1L);

        assertEquals(TableStatus.OCCUPIED, table.getStatus());
    }

    @Test
    void shouldReleaseTable() {
        RestaurantTable table = new RestaurantTable(1, null, null);

        when(repository.findById(anyLong()))
            .thenReturn(Optional.of(table));

        service.release(1L);

        assertEquals(TableStatus.FREE, table.getStatus());
    }

    @Test
    void shouldDeactivateTable() {
        RestaurantTable table = new RestaurantTable(1, null, null);

        when(repository.findById(anyLong()))
            .thenReturn(Optional.of(table));

        TableResponse result = service.deactivate(1L);

        assertEquals(TableStatus.INACTIVE, result.status());
    }

    @Test
    void shouldActivateTable() {
        RestaurantTable table = new RestaurantTable(1, null, null);

        when(repository.findById(anyLong()))
            .thenReturn(Optional.of(table));

        TableResponse result = service.activate(1L);

        assertEquals(TableStatus.FREE, result.status());
    }

    @Test
    void shouldDeleteTable() {
        RestaurantTable table = new RestaurantTable(1, null, null).setId(1L);

        when(repository.findById(anyLong())).thenReturn(Optional.of(table));

        service.delete(1L);

        verify(repository).delete(table);
        verify(repository).flush();
    }
}