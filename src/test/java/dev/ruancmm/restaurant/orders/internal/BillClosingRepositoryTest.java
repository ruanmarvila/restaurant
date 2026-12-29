package dev.ruancmm.restaurant.orders.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.Optional;

import jakarta.persistence.EntityManager;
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
class BillClosingRepositoryTest {

    @Autowired
    private BillClosingRepository repository;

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

    private BillClosing createBillClosing(Order order) {
        return new BillClosing(
            order,
            new BigDecimal("100.00"),
            new BigDecimal("10.00"),
            new BigDecimal("5.00"),
            new BigDecimal("105.00")
        );
    }

    @Test
    void shouldReturnTrueWhenOrderHasBillClosing() {
        Order order = createOrder(1);

        repository.save(createBillClosing(order));

        em.flush();
        em.clear();

        assertTrue(repository.existsByOrderId(order.getId()));
    }

    @Test
    void shouldReturnFalseWhenOrderHasNoBillClosing() {
        Order order = createOrder(1);

        em.flush();
        em.clear();

        assertFalse(repository.existsByOrderId(order.getId()));
    }

    @Test
    void shouldFindBillClosingByOrderId() {
        Order order = createOrder(1);

        BillClosing bill = repository.save(createBillClosing(order));

        em.flush();
        em.clear();

        Optional<BillClosing> result = repository.findByOrderId(order.getId());

        assertTrue(result.isPresent());

        BillClosing found = result.orElseThrow();

        assertEquals(bill.getId(), found.getId());
        assertEquals(order.getId(), found.getOrder().getId());
        assertEquals(new BigDecimal("100.00"), found.getSubtotal());
        assertEquals(new BigDecimal("10.00"), found.getServiceFee());
        assertEquals(new BigDecimal("5.00"), found.getDiscount());
        assertEquals(new BigDecimal("105.00"), found.getTotal());
        assertNotNull(found.getClosedAt());
    }

    @Test
    void shouldReturnEmptyWhenBillClosingDoesNotExistForOrder() {
        Order order = createOrder(1);

        em.flush();
        em.clear();

        Optional<BillClosing> result = repository.findByOrderId(order.getId());

        assertTrue(result.isEmpty());
    }
}
