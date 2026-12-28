package dev.ruancmm.restaurant.tables.internal;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;

import dev.ruancmm.restaurant.TestcontainersConfiguration;
import jakarta.persistence.EntityManager;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(TestcontainersConfiguration.class)
class TableRepositoryTest {

    @Autowired
    private RestaurantTableRepository repository;

    @Autowired
    private EntityManager em;

    @Test
    void shouldReturnTrueWhenNumberExists() {
        RestaurantTable table = new RestaurantTable(10, "Table", 2);
        repository.save(table);

        em.flush();
        em.clear();

        boolean result = repository.existsByNumber(10);

        assertTrue(result);
    }

    @Test
    void shouldReturnFalseWhenNumberDoesNotExist() {
        boolean result = repository.existsByNumber(999);

        assertFalse(result);
    }

    @Test
    void shouldReturnTrueWhenNumberExistsInAnotherTable() {
        RestaurantTable table = new RestaurantTable(11, "Table", 2);
        RestaurantTable table2 = new RestaurantTable(12, "Table", 2);
        repository.saveAll(List.of(table, table2));

        em.flush();
        em.clear();

        boolean result = repository.existsByNumberAndIdNot(11, table2.getId());

        assertTrue(result);
    }

    @Test
    void shouldReturnFalseWhenNumberDoesNotExistInAnotherTable() {
        boolean result = repository.existsByNumberAndIdNot(999, 1L);

        assertFalse(result);
    }

    @Test
    void shouldReturnFalseWhenNumberExistsInCurrentTable() {
        RestaurantTable table = new RestaurantTable(14, "Table", 2);
        repository.save(table);

        em.flush();
        em.clear();

        boolean result = repository.existsByNumberAndIdNot(14, table.getId());

        assertFalse(result);
    }
}
