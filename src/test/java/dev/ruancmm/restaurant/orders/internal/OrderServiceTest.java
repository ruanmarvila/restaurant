package dev.ruancmm.restaurant.orders.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import dev.ruancmm.restaurant.core.ConflictException;
import dev.ruancmm.restaurant.core.ResourceNotFoundException;
import dev.ruancmm.restaurant.products.ProductApi;
import dev.ruancmm.restaurant.products.ProductSummary;
import dev.ruancmm.restaurant.tables.TableApi;
import dev.ruancmm.restaurant.tables.TableSummary;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository repository;

    @Mock
    private OrderItemRepository itemRepository;

    @Mock
    private TableApi tableApi;

    @Mock
    private ProductApi productApi;

    @InjectMocks
    private OrderService service;

    private Order createOrder(Long id, Long tableId, OrderStatus status) {
        Order order = new Order(tableId, status, "Test order");
        order.setId(id);
        return order;
    }

    private TableSummary createTable(Long id) {
        return new TableSummary(id, 1, "Table 1", 4);
    }

    private ProductSummary createProduct(Long id, boolean available) {
        return new ProductSummary(
            id,
            "Product " + id,
            new BigDecimal("15.00"),
            available,
            10
        );
    }

    @Test
    void shouldMarkOrderAsPaidAndReleaseTable() {
        Order order = createOrder(1L, 1L, OrderStatus.CLOSED);

        when(repository.findById(1L)).thenReturn(Optional.of(order));

        service.markPaid(1L);

        assertEquals(OrderStatus.PAID, order.getStatus());
        
        verify(tableApi).release(1L);
    }

    @Test
    void shouldThrowWhenMarkingNonexistentOrderAsPaid() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
            ResourceNotFoundException.class,
            () -> service.markPaid(1L)
        );

        verifyNoInteractions(tableApi);
    }

    @Test
    void shouldNotReleaseTableWhenPaymentIsRejected() {
        Order order = createOrder(1L, 1L, OrderStatus.OPEN);

        when(repository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(
            ConflictException.class,
            () -> service.markPaid(1L)
        );

        assertEquals(OrderStatus.OPEN, order.getStatus());
        verifyNoInteractions(tableApi);
    }

    @Test
    void shouldOpenOrderAndOccupyTable() {
        TableSummary table = createTable(1L);

        when(tableApi.getById(1L)).thenReturn(table);
        
        when(repository.save(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(10L);
            return order;
        });

        OrderResponse response = service.open(
            new OrderRequest(1L, "Test order")
        );

        assertEquals(10L, response.id());
        assertEquals(1L, response.tableId());
        assertEquals(1, response.tableNumber());
        assertEquals(OrderStatus.OPEN, response.status());
        assertEquals("Test order", response.observation());

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(repository).save(captor.capture());

        assertEquals(OrderStatus.OPEN, captor.getValue().getStatus());
        assertEquals(1L, captor.getValue().getTableId());

        verify(tableApi).occupy(1L);
    }

    @Test
    void shouldNotSaveOrderWhenTableCannotBeOccupied() {
        TableSummary table = createTable(1L);

        when(tableApi.getById(1L)).thenReturn(table);
        
        doThrow(new ConflictException("Table is not available"))
            .when(tableApi).occupy(1L);

        assertThrows(ConflictException.class, () ->
            service.open(new OrderRequest(1L, null))
        );

        verify(repository, never()).save(any(Order.class));
    }

    @Test
    void shouldListOrdersWithTableInformation() {
        Order first = createOrder(1L, 1L, OrderStatus.OPEN);
        Order second = createOrder(2L, 2L, OrderStatus.CLOSED);

        PageRequest pageable = PageRequest.of(0, 10);
        Page<Order> page = new PageImpl<>(List.of(first, second), pageable, 2);

        TableSummary firstTable = new TableSummary(1L, 1, "Table 1", 4);
        TableSummary secondTable = new TableSummary(2L, 2, "Table 2", 6);

        when(repository.findAll(pageable)).thenReturn(page);

        when(tableApi.findAllByIds(Set.of(1L, 2L))).thenReturn(
            Map.of(
                1L, firstTable,
                2L, secondTable
            )
        );

        Page<OrderResponse> result = service.list(pageable);

        assertEquals(2, result.getTotalElements());
        assertEquals(1L, result.getContent().get(0).id());
        assertEquals(2L, result.getContent().get(1).id());
        assertEquals(1, result.getContent().get(0).tableNumber());

        verify(tableApi).findAllByIds(Set.of(1L, 2L));
    }

    @Test
    void shouldReturnEmptyPageWhenThereAreNoOrders() {
        PageRequest pageable = PageRequest.of(0, 10);

        when(repository.findAll(pageable)).thenReturn(
            Page.empty(pageable)
        );

        Page<OrderResponse> result = service.list(pageable);

        assertTrue(result.isEmpty());
        verify(tableApi).findAllByIds(Set.of());
    }

    @Test
    void shouldGetOrderById() {
        Order order = createOrder(1L, 1L, OrderStatus.OPEN);
        TableSummary table = createTable(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(order));
        when(tableApi.getById(1L)).thenReturn(table);

        OrderResponse response = service.getById(1L);

        assertEquals(1L, response.id());
        assertEquals(1L, response.tableId());
        assertEquals(1, response.tableNumber());
        assertEquals(OrderStatus.OPEN, response.status());

        verify(tableApi).getById(1L);
    }

    @Test
    void shouldThrowWhenGettingNonexistentOrder() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
            () -> service.getById(1L));

        verifyNoInteractions(tableApi);
    }

    @Test
    void shouldAddItemToOpenOrder() {
        Order order = createOrder(1L, 1L, OrderStatus.OPEN);
        ProductSummary product = createProduct(5L, true);

        when(repository.findById(1L)).thenReturn(Optional.of(order));
        when(productApi.getById(5L)).thenReturn(product);
        when(itemRepository.save(any(OrderItem.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        OrderItemResponse response = service.addItem(
            1L,
            new OrderItemRequest(5L, 2, "No onions")
        );

        assertEquals(1L, response.orderId());
        assertEquals(5L, response.productId());
        assertEquals("Product 5", response.productName());
        assertEquals(2, response.quantity());
        assertEquals(new BigDecimal("15.00"), response.unitPrice());
        assertEquals(new BigDecimal("30.00"), response.total());
        assertEquals("No onions", response.observation());
        assertEquals(OrderItemStatus.PENDING, response.status());

        ArgumentCaptor<OrderItem> captor =
            ArgumentCaptor.forClass(OrderItem.class);

        verify(itemRepository).save(captor.capture());

        OrderItem saved = captor.getValue();
        assertEquals(order, saved.getOrder());
        assertEquals(5L, saved.getProductId());
        assertEquals(2, saved.getQuantity());
        assertEquals(new BigDecimal("15.00"), saved.getUnitPrice());
    }

    @Test
    void shouldThrowWhenAddingItemToNonexistentOrder() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
            service.addItem(1L, new OrderItemRequest(5L, 2, null))
        );

        verifyNoInteractions(productApi, itemRepository);
    }

    @Test
    void shouldRejectAddingItemWhenOrderIsNotOpen() {
        Order order = createOrder(1L, 1L, OrderStatus.CLOSED);

        when(repository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(ConflictException.class, () ->
            service.addItem(1L, new OrderItemRequest(5L, 2, null))
        );

        verifyNoInteractions(productApi, itemRepository);
    }

    @Test
    void shouldRejectAddingUnavailableProduct() {
        Order order = createOrder(1L, 1L, OrderStatus.OPEN);
        ProductSummary product = createProduct(5L, false);

        when(repository.findById(1L)).thenReturn(Optional.of(order));
        when(productApi.getById(5L)).thenReturn(product);

        assertThrows(ConflictException.class, () ->
            service.addItem(1L, new OrderItemRequest(5L, 2, null))
        );

        verifyNoInteractions(itemRepository);
    }

    @Test
    void shouldListOrderItemsWithProductInformation() {
        Order order = createOrder(1L, 1L, OrderStatus.OPEN);

        OrderItem first = new OrderItem(
            order, 5L, 2, new BigDecimal("15.00"), "No onions"
        );

        OrderItem second = new OrderItem(
            order, 6L, 1, new BigDecimal("20.00"), null
        );

        when(itemRepository.findByOrderId(1L))
            .thenReturn(List.of(first, second));

        when(productApi.findAllByIds(Set.of(5L, 6L)))
            .thenReturn(Map.of(
                5L, createProduct(5L, true),
                6L, createProduct(6L, true)
            ));

        List<OrderItemResponse> result = service.listItems(1L);

        assertEquals(2, result.size());

        assertEquals(5L, result.get(0).productId());
        assertEquals("Product 5", result.get(0).productName());
        assertEquals(2, result.get(0).quantity());
        assertEquals(new BigDecimal("30.00"), result.get(0).total());
        assertEquals("No onions", result.get(0).observation());

        assertEquals(6L, result.get(1).productId());
        assertEquals("Product 6", result.get(1).productName());
        assertEquals(new BigDecimal("20.00"), result.get(1).total());

        verify(productApi).findAllByIds(Set.of(5L, 6L));
    }

    @Test
    void shouldReturnEmptyListWhenOrderHasNoItems() {
        when(itemRepository.findByOrderId(1L)).thenReturn(List.of());
        when(productApi.findAllByIds(Set.of())).thenReturn(Map.of());

        List<OrderItemResponse> result = service.listItems(1L);

        assertTrue(result.isEmpty());

        verify(productApi).findAllByIds(Set.of());
    }
}

