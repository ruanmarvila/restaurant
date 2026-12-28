package dev.ruancmm.restaurant.tables;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import dev.ruancmm.restaurant.IntegrationTestBase;
import dev.ruancmm.restaurant.core.ResourceNotFoundException;

class TableIntegrationTest extends IntegrationTestBase {

    @Autowired
    private TableApi tableApi;

    @Test
    void shouldOccupy() throws Exception {
        long tableId = api.createTable(1);
        tableApi.occupy(tableId);

        assertEquals("OCCUPIED", statusOf(tableId));
    }

    @Test
    void shouldReleaseOccupiedTable() throws Exception {
        long tableId = api.createTable(1);
        tableApi.occupy(tableId);
        tableApi.release(tableId);

        assertEquals("FREE", statusOf(tableId));
    }

    @Test
    void shouldRejectWhenOccupyUnknownTable() {
        assertThrows(ResourceNotFoundException.class, () -> tableApi.occupy(999L));
    }

    @Test
    void shouldReturnTable() throws Exception {
        long tableId = api.createTable(1);

        TableSummary result = tableApi.getById(tableId);

        assertEquals(1, result.number());
        assertEquals(4, result.capacity());
    }

    @Test
    void shouldReturnOnlyExistsTables() throws Exception {
        long table1 = api.createTable(1);
        long table2 = api.createTable(2);

        Map<Long, TableSummary> result = tableApi.findAllByIds(List.of(table1, table2, 999L));

        assertEquals(Set.of(table1, table2), result.keySet());
        assertEquals(2, result.get(table2).number());        
    }

    @Test
    void shouldReturnAllTablesOrderByNumber() throws Exception {
        api.createTable(7);
        api.createTable(1);
        api.createTable(4);

        api.getTables()
            .andExpect(jsonPath("$[0].number").value(1))
            .andExpect(jsonPath("$[1].number").value(4))
            .andExpect(jsonPath("$[2].number").value(7));
    }

    @Test
    void shouldRejectDeactivateInOccupiedTable() throws Exception {
        long tableId = api.createTable(10);
        tableApi.occupy(tableId);

        api.deactivate(tableId).andExpect(status().isConflict());
        api.getTable(tableId).andExpect(jsonPath("$.status").value("OCCUPIED"));
    }

    @Test
    void shouldReturn409WhenTableCannotBeDeleted() throws Exception {
        long tableId = api.createTable(1);
        tableApi.occupy(tableId);

        api.deleteTable(tableId).andExpect(status().isConflict());
        api.getTable(tableId).andExpect(jsonPath("$.status").value("OCCUPIED"));
    }

    private String statusOf(long tableId) {
        return jdbc.queryForObject(
            "SELECT status FROM restaurant_tables WHERE id = ?", String.class, tableId);
    }
}
