package dev.ruancmm.restaurant.orders.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import jakarta.persistence.EntityManager;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import dev.ruancmm.restaurant.TestcontainersConfiguration;
import dev.ruancmm.restaurant.support.DbFixtures;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({TestcontainersConfiguration.class, DbFixtures.class})
class OrderItemRepositoryTest {

    @Autowired
    private OrderItemRepository repository;

    @Autowired
    private EntityManager em;

    @Autowired
    private DbFixtures fixtures;

    private Order createOrder(int tableNumber) {
        long tableId = fixtures.table(tableNumber);

        Order order = new Order(tableId, null, null);
        em.persist(order);

        return order;
    }

    private long createProduct(String name, BigDecimal price) {
        long categoryId = fixtures.category("Category " + name);
        return fixtures.product(categoryId, name, price);
    }

    private OrderItem createItem(
        Order order,
        Long productId,
        OrderItemStatus status
    ) {
        OrderItem item = new OrderItem(order, productId, 1, new BigDecimal("10.00"),null);

        if (status == OrderItemStatus.IN_PREPARATION) {
            item.changeStatus(
                status,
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
        }
        return item;
    }

    @Test
    void shouldFindItemsByOrderId() {
        Order order = createOrder(1);
        Order anotherOrder = createOrder(2);

        long product1 = createProduct("Product 1", new BigDecimal("10.00"));
        long product2 = createProduct("Product 2", new BigDecimal("20.00"));
        long product3 = createProduct("Product 3", new BigDecimal("30.00"));

        repository.saveAll(List.of(
            createItem(order, product1, OrderItemStatus.PENDING),
            createItem(order, product2, OrderItemStatus.PENDING),
            createItem(anotherOrder, product3, OrderItemStatus.PENDING)
        ));

        em.flush();
        em.clear();

        List<OrderItem> items = repository.findByOrderId(order.getId());

        assertEquals(2, items.size());
        assertTrue(items.stream().allMatch(item -> item.getOrder().getId().equals(order.getId())));
    }

    @Test
    void shouldFindItemsByStatusOrderedByIdAsc() {
        Order order = createOrder(1);

        long product1 = createProduct("Product 1", new BigDecimal("10.00"));
        long product2 = createProduct("Product 2", new BigDecimal("20.00"));
        long product3 = createProduct("Product 3", new BigDecimal("30.00"));

        repository.saveAll(List.of(
            createItem(order, product1, OrderItemStatus.PENDING),
            createItem(order, product2, OrderItemStatus.READY),
            createItem(order, product3, OrderItemStatus.PENDING)
        ));

        em.flush();
        em.clear();

        List<OrderItem> items = repository.findByStatusOrderByIdAsc(OrderItemStatus.PENDING);

        assertEquals(2, items.size());
        assertEquals(
            List.of(product1, product3), 
            items.stream().map(OrderItem::getProductId).toList()
        );

        assertTrue(items.get(0).getId() < items.get(1).getId());
    }

    @Test
    void shouldFindItemsByOrderIdAndStatusNot() {
        Order order = createOrder(1);
        Order anotherOrder = createOrder(2);

        long product1 = createProduct("Product 1", new BigDecimal("10.00"));
        long product2 = createProduct("Product 2", new BigDecimal("20.00"));
        long product3 = createProduct("Product 3", new BigDecimal("30.00"));

        repository.saveAll(List.of(
            createItem(order, product1, OrderItemStatus.PENDING),
            createItem(order, product2, OrderItemStatus.READY),
            createItem(anotherOrder, product3, OrderItemStatus.PENDING)
        ));

        em.flush();
        em.clear();

        List<OrderItem> items = repository.findByOrderIdAndStatusNot(
            order.getId(),
            OrderItemStatus.READY
        );

        assertEquals(1, items.size());
        assertEquals(product1, items.get(0).getProductId());
        assertEquals(OrderItemStatus.PENDING, items.get(0).getStatus());
    }

    @Test
    void shouldReturnTrueWhenOrderHasItemWithOneOfTheGivenStatuses() {
        Order order = createOrder(1);

        long product = createProduct("Product 1", new BigDecimal("10.00"));

        repository.save(createItem(order, product, OrderItemStatus.READY));

        em.flush();
        em.clear();

        boolean exists = repository.existsByOrderIdAndStatusIn(
            order.getId(),
            OrderItemStatus.openStatus()
        );

        assertTrue(exists);
    }

    @Test
    void shouldReturnFalseWhenOrderHasNoItemWithTheGivenStatuses() {
        Order order = createOrder(1);

        long product = createProduct("Product 1", new BigDecimal("10.00"));

        repository.save(
            createItem(order, product, OrderItemStatus.PENDING)
        );

        em.flush();
        em.clear();

        boolean exists = repository.existsByOrderIdAndStatusIn(
            order.getId(),
            List.of(OrderItemStatus.READY)
        );

        assertFalse(exists);
    }

    @Test
    void shouldFindItemsWithOrderWhenStatusMatchesAndPreparationHasStarted() {
        Order order = createOrder(1);

        long product1 = createProduct("Product 1", new BigDecimal("10.00"));
        long product2 = createProduct("Product 2", new BigDecimal("20.00"));
        long product3 = createProduct("Product 3", new BigDecimal("30.00"));

        repository.saveAll(List.of(
            createItem(order, product1, OrderItemStatus.IN_PREPARATION),
            createItem(order, product2, OrderItemStatus.PENDING),
            createItem(order, product3, OrderItemStatus.READY)
        ));

        em.flush();
        em.clear();

        List<OrderItem> items = repository.findItemWithOrder(OrderItemStatus.IN_PREPARATION);

        assertEquals(1, items.size());

        OrderItem item = items.get(0);

        assertEquals(product1, item.getProductId());
        assertNotNull(item.getPreparationStartedAt());
        assertEquals(OrderItemStatus.IN_PREPARATION, item.getStatus());

        assertTrue(Hibernate.isInitialized(item.getOrder()));
    }
}
