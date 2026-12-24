package dev.ruancmm.restaurant.tables;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;

import dev.ruancmm.restaurant.IntegrationTestBase;

class TableIntegrationTest extends IntegrationTestBase {

    @Test
    void shouldRejectDeactivateInOccupiedTable() throws Exception {
        long tableId = api.createTable(10);
        api.openOrder(tableId);

        api.deactivate(tableId)
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.messages[0]")
                .value("table 10 cannot change from OCCUPIED to INACTIVE"));

        api.getTable(tableId)
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("OCCUPIED"));
    }
}
