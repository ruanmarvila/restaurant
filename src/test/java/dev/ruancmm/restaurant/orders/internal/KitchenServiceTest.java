package dev.ruancmm.restaurant.orders.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dev.ruancmm.restaurant.core.ConflictException;
import dev.ruancmm.restaurant.core.ResourceNotFoundException;
import dev.ruancmm.restaurant.products.ProductApi;
import dev.ruancmm.restaurant.products.ProductSummary;
import dev.ruancmm.restaurant.tables.TableApi;
import dev.ruancmm.restaurant.tables.TableSummary;

@ExtendWith(MockitoExtension.class)
class KitchenServiceTest {

    @Mock
    private OrderItemRepository itemRepository;

    @Mock
    private TableApi tableApi;

    @Mock
    private ProductApi productApi;

    @InjectMocks
    private KitchenService kitchenService;

    @Test
    void shouldListPendingItems() {
        TableSummary table = new TableSummary(10L, 5, null, 4);
        ProductSummary product = new ProductSummary(
            100L, "Pizza", new BigDecimal("30.00"), true, 10
        );
        OrderItem item = createItem(10L, 1L, 10L, 100L);

        when(itemRepository.findByStatusOrderByIdAsc(OrderItemStatus.PENDING))
            .thenReturn(List.of(item));
        when(tableApi.findAllByIds(Set.of(10L)))
            .thenReturn(Map.of(10L, table));
        when(productApi.findAllByIds(Set.of(100L)))
            .thenReturn(Map.of(100L, product));

        List<KitchenItemResponse> result = kitchenService.listPendingItems();

        assertEquals(1, result.size());

        KitchenItemResponse response = result.get(0);
        assertEquals(1L, response.itemId());
        assertEquals(10L, response.orderId());
        assertEquals(5, response.tableNumber());
        assertEquals("Pizza", response.productName());
        assertEquals(OrderItemStatus.PENDING, response.status());

        verify(itemRepository).findByStatusOrderByIdAsc(OrderItemStatus.PENDING);
        verify(tableApi).findAllByIds(Set.of(10L));
        verify(productApi).findAllByIds(Set.of(100L));
    }

    @Test
    void shouldListInPreparationItems() {
        TableSummary table = new TableSummary(20L, 8, null, 4);
        ProductSummary product = new ProductSummary(
            200L, "Burger", new BigDecimal("25.00"), true, 15
        );
        OrderItem item = createItem(20L, 2L, 20L, 200L);
        item.changeStatus(OrderItemStatus.IN_PREPARATION, Instant.now());

        when(itemRepository.findByStatusOrderByIdAsc(OrderItemStatus.IN_PREPARATION))
            .thenReturn(List.of(item));
        when(tableApi.findAllByIds(Set.of(20L)))
            .thenReturn(Map.of(20L, table));
        when(productApi.findAllByIds(Set.of(200L)))
            .thenReturn(Map.of(200L, product));

        List<KitchenItemResponse> result = kitchenService.listInPreparationItems();

        assertEquals(1, result.size());

        KitchenItemResponse response = result.get(0);
        assertEquals(2L, response.itemId());
        assertEquals(20L, response.orderId());
        assertEquals(8, response.tableNumber());
        assertEquals("Burger", response.productName());
        assertEquals(OrderItemStatus.IN_PREPARATION, response.status());

        verify(itemRepository).findByStatusOrderByIdAsc(OrderItemStatus.IN_PREPARATION);
    }

    @Test
    void shouldReturnEmptyListWhenThereAreNoPendingItems() {
        when(itemRepository.findByStatusOrderByIdAsc(OrderItemStatus.PENDING))
            .thenReturn(List.of());

        List<KitchenItemResponse> result = kitchenService.listPendingItems();

        assertTrue(result.isEmpty());

        verify(tableApi).findAllByIds(Set.of());
        verify(productApi).findAllByIds(Set.of());
    }

    @Test
    void shouldChangeItemStatus() {
        TableSummary table = new TableSummary(10L, 5, null, 4);
        ProductSummary product = new ProductSummary(
            100L, "Pizza", new BigDecimal("30.00"), true, 10
        );
        OrderItem item = createItem(10L, 1L, 10L, 100L);

        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(tableApi.getById(10L)).thenReturn(table);
        when(productApi.getById(100L)).thenReturn(product);

        KitchenItemResponse result = kitchenService.changeStatus(
            1L, OrderItemStatus.IN_PREPARATION
        );

        assertEquals(1L, result.itemId());
        assertEquals(10L, result.orderId());
        assertEquals(5, result.tableNumber());
        assertEquals("Pizza", result.productName());
        assertEquals(OrderItemStatus.IN_PREPARATION, result.status());

        verify(tableApi).getById(10L);
        verify(productApi).getById(100L);
    }

    @Test
    void shouldRejectWhenItemDoesNotExist() {
        when(itemRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
            ResourceNotFoundException.class,
            () -> kitchenService.changeStatus(99L, OrderItemStatus.IN_PREPARATION)
        );

        verifyNoInteractions(tableApi, productApi);
    }

    @Test
    void shouldNotCallApisWhenStatusTransitionIsInvalid() {
        OrderItem item = createItem(10L, 1L, 10L, 100L);

        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));

        assertThrows(
            ConflictException.class,
            () -> kitchenService.changeStatus(1L, OrderItemStatus.DELIVERED)
        );

        verifyNoInteractions(tableApi, productApi);
    }

    private OrderItem createItem(
        Long tableId,
        Long itemId,
        Long orderId,
        Long productId
    ) {
        Order order = new Order(tableId, OrderStatus.OPEN, null).setId(orderId);

        OrderItem item = new OrderItem(
            order, productId, 2, new BigDecimal("30.00"), null).setId(itemId);

        return item;
    }
}
