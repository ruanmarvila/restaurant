package dev.ruancmm.restaurant.orders.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dev.ruancmm.restaurant.core.ConflictException;
import dev.ruancmm.restaurant.core.ResourceNotFoundException;
import dev.ruancmm.restaurant.orders.BillSummary;
import dev.ruancmm.restaurant.tables.TableApi;
import dev.ruancmm.restaurant.tables.TableSummary;

@ExtendWith(MockitoExtension.class)
class BillClosingServiceTest {

    @Mock
    private BillClosingRepository repository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderItemRepository itemRepository;

    @Mock
    private TableApi tableApi;

    @InjectMocks
    private BillClosingService service;

    private Order createOrder(Long id, OrderStatus status) {
        Order order = new Order(1L, status, "Test order").setId(id);
        return order;
    }

    private OrderItem createItem(
        Order order,
        Long productId,
        Integer quantity,
        BigDecimal price,
        OrderItemStatus status
    ) {
        OrderItem item = new OrderItem(
            order,
            productId,
            quantity,
            price,
            null
        );

        if (status == OrderItemStatus.IN_PREPARATION) {
            item.changeStatus(
                OrderItemStatus.IN_PREPARATION,
                Instant.parse("2026-12-29T12:00:00Z")
            );
        } else if (status == OrderItemStatus.READY) {
            item.changeStatus(
                OrderItemStatus.IN_PREPARATION,
                Instant.parse("2026-12-29T12:00:00Z")
            );
            item.changeStatus(
                OrderItemStatus.READY,
                Instant.parse("2026-12-29T12:15:00Z")
            );
        } else if (status == OrderItemStatus.DELIVERED) {
            item.changeStatus(
                OrderItemStatus.IN_PREPARATION,
                Instant.parse("2026-12-29T12:00:00Z")
            );
            item.changeStatus(
                OrderItemStatus.READY,
                Instant.parse("2026-12-29T12:15:00Z")
            );
            item.changeStatus(
                OrderItemStatus.DELIVERED,
                Instant.parse("2026-12-29T12:20:00Z")
            );
        } else if (status == OrderItemStatus.CANCELED) {
            item.changeStatus(
                OrderItemStatus.CANCELED,
                Instant.parse("2026-12-29T12:20:00Z")
            );
        }

        return item;
    }

    private TableSummary createTable() {
        return new TableSummary(1L, 1, "Table 1", 4);
    }

    @Test
    void shouldReturnPayableBill() {
        Order order = createOrder(1L, OrderStatus.CLOSED);

        BillClosing bill = new BillClosing(
            order,
            new BigDecimal("100.00"),
            new BigDecimal("10.00"),
            new BigDecimal("5.00"),
            new BigDecimal("105.00")
        );

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(repository.findByOrderId(1L)).thenReturn(Optional.of(bill));

        BillSummary result = service.getPayable(1L);

        assertEquals(1L, result.orderId());
        assertEquals(new BigDecimal("105.00"), result.total());
    }

    @Test
    void shouldRejectWhenOrderDoesNotExistOnGetPayable() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(
            ResourceNotFoundException.class,
            () -> service.getPayable(1L)
        );

        verifyNoInteractions(repository);
    }

    @Test
    void shouldRejectGettingPayableWhenOrderIsNotClosed() {
        Order order = createOrder(1L, OrderStatus.OPEN);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(
            ConflictException.class,
            () -> service.getPayable(1L)
        );

        verifyNoInteractions(repository);
    }

    @Test
    void shouldRejectWhenClosedOrderHasNoBill() {
        Order order = createOrder(1L, OrderStatus.CLOSED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(repository.findByOrderId(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
            () -> service.getPayable(1L));
    }

    @Test
    void shouldCloseBillSuccessfully() {
        Order order = createOrder(1L, OrderStatus.OPEN);

        List<OrderItem> items = List.of(
            createItem(
                order, 1L, 2,
                new BigDecimal("15.00"),
                OrderItemStatus.DELIVERED
            ),
            createItem(
                order, 2L, 1,
                new BigDecimal("20.00"),
                OrderItemStatus.DELIVERED
            )
        );

        TableSummary table = createTable();

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(repository.existsByOrderId(1L)).thenReturn(false);
        when(itemRepository.findByOrderId(1L)).thenReturn(items);
        when(itemRepository.existsByOrderIdAndStatusIn(eq(1L), any())).thenReturn(false);
        when(tableApi.getById(1L)).thenReturn(table);

        when(repository.save(any(BillClosing.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        BillClosingRequest request = new BillClosingRequest(
            new BigDecimal("10.00"),
            new BigDecimal("5.00")
        );

        service.closeBill(1L, request);

        assertEquals(OrderStatus.CLOSED, order.getStatus());

        ArgumentCaptor<BillClosing> captor =
            ArgumentCaptor.forClass(BillClosing.class);

        verify(repository).save(captor.capture());

        BillClosing saved = captor.getValue();

        assertEquals(new BigDecimal("50.00"), saved.getSubtotal());
        assertEquals(new BigDecimal("10.00"), saved.getServiceFee());
        assertEquals(new BigDecimal("5.00"), saved.getDiscount());
        assertEquals(new BigDecimal("55.00"), saved.getTotal());

        verify(orderRepository).save(order);
        verify(tableApi).getById(1L);
    }

    @Test
    void shouldIgnoreCanceledItemsWhenCalculatingSubtotal() {
        Order order = createOrder(1L, OrderStatus.OPEN);

        List<OrderItem> items = List.of(
            createItem(
                order, 1L, 2,
                new BigDecimal("15.00"),
                OrderItemStatus.DELIVERED
            ),
            createItem(
                order, 2L, 1,
                new BigDecimal("20.00"),
                OrderItemStatus.CANCELED
            )
        );

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(repository.existsByOrderId(1L)).thenReturn(false);
        when(itemRepository.findByOrderId(1L)).thenReturn(items);
        when(itemRepository.existsByOrderIdAndStatusIn(
            eq(1L), any()
        )).thenReturn(false);
        when(tableApi.getById(1L)).thenReturn(createTable());

        when(repository.save(any(BillClosing.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        BillClosingRequest request = new BillClosingRequest(
            BigDecimal.ZERO,
            BigDecimal.ZERO
        );

        service.closeBill(1L, request);

        ArgumentCaptor<BillClosing> captor =
            ArgumentCaptor.forClass(BillClosing.class);

        verify(repository).save(captor.capture());

        assertEquals(
            new BigDecimal("30.00"),
            captor.getValue().getSubtotal()
        );
    }

    @Test
    void shouldRejectWhenOrderDoesNotExistOnCloseBill() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        BillClosingRequest request = new BillClosingRequest(
            BigDecimal.ZERO,
            BigDecimal.ZERO
        );

        assertThrows(ResourceNotFoundException.class,
            () -> service.closeBill(1L, request));

        verifyNoInteractions(repository, itemRepository, tableApi);
    }

    @Test
    void shouldRejectClosingAlreadyClosedOrder() {
        Order order = createOrder(1L, OrderStatus.CLOSED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        BillClosingRequest request = new BillClosingRequest(
            BigDecimal.ZERO,
            BigDecimal.ZERO
        );

        assertThrows(ConflictException.class,
            () -> service.closeBill(1L, request));

        verifyNoInteractions(repository, itemRepository, tableApi);
    }

    @Test
    void shouldRejectClosingOrderWithExistingBill() {
        Order order = createOrder(1L, OrderStatus.OPEN);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(repository.existsByOrderId(1L)).thenReturn(true);

        BillClosingRequest request = new BillClosingRequest(
            BigDecimal.ZERO,
            BigDecimal.ZERO
        );

        assertThrows(ConflictException.class,
            () -> service.closeBill(1L, request));

        verify(itemRepository, never()).findByOrderId(1L);
        verify(repository, never()).save(any(BillClosing.class));
    }

    @Test
    void shouldRejectClosingOrderWithoutItems() {
        Order order = createOrder(1L, OrderStatus.OPEN);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(repository.existsByOrderId(1L)).thenReturn(false);
        when(itemRepository.findByOrderId(1L)).thenReturn(List.of());

        BillClosingRequest request = new BillClosingRequest(
            BigDecimal.ZERO,
            BigDecimal.ZERO
        );

        assertThrows(ConflictException.class,
            () -> service.closeBill(1L, request));

        verify(repository, never()).save(any(BillClosing.class));
    }

    @Test
    void shouldRejectClosingWhenThereAreItemsWithOpenStatus() {
        Order order = createOrder(1L, OrderStatus.OPEN);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(repository.existsByOrderId(1L)).thenReturn(false);
        when(itemRepository.findByOrderId(1L)).thenReturn(
            List.of(createItem(
                order, 1L, 1,
                new BigDecimal("10.00"),
                OrderItemStatus.IN_PREPARATION
            ))
        );

        when(itemRepository.existsByOrderIdAndStatusIn(
            eq(1L), any()
        )).thenReturn(true);

        BillClosingRequest request = new BillClosingRequest(
            BigDecimal.ZERO,
            BigDecimal.ZERO
        );

        assertThrows(ConflictException.class,
            () -> service.closeBill(1L, request));

        verify(repository, never()).save(any(BillClosing.class));
    }

    @Test
    void shouldGetBillByOrderId() {
        Order order = createOrder(1L, OrderStatus.CLOSED);

        BillClosing bill = new BillClosing(
            order,
            new BigDecimal("100.00"),
            new BigDecimal("10.00"),
            new BigDecimal("5.00"),
            new BigDecimal("105.00")
        );

        when(repository.findByOrderId(1L)).thenReturn(Optional.of(bill));
        when(tableApi.getById(1L)).thenReturn(createTable());

        BillClosingResponse result = service.getByOrderId(1L);

        assertNotNull(result);
        verify(tableApi).getById(1L);
    }

    @Test
    void shouldRejectWhenBillDoesNotExist() {
        when(repository.findByOrderId(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
            () -> service.getByOrderId(1L));

        verifyNoInteractions(tableApi);
    }
}
