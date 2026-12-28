package dev.ruancmm.restaurant.tables.internal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import dev.ruancmm.restaurant.core.ConflictException;
import dev.ruancmm.restaurant.core.ResourceNotFoundException;

@WebMvcTest(TableController.class)
class TableControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TableService service; 

    @Test
    void shouldCreateTable() throws Exception {
        TableResponse response = new TableResponse(1L, 1, null, 4, TableStatus.FREE);

        when(service.create(any(TableRequest.class))).thenReturn(response);

        mockMvc.perform(post("/tables")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "number": 1,
                    "description": null,
                    "capacity": 4
                }
                """))
            .andExpect(status().isCreated())
            .andExpect(redirectedUrl("/tables/1"))
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.number").value(1))
            .andExpect(jsonPath("$.status").value("FREE"));

        verify(service).create(new TableRequest(1, null, 4));
    }

    @Test
    void shouldReturn409WhenNumberIsAlreadyInUse() throws Exception {
        doThrow(new ConflictException("Table number already exists: 1"))
            .when(service).create(any(TableRequest.class));

        mockMvc.perform(post("/tables")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "number": 1,
                    "description": null,
                    "capacity": 4
                }
                """))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.messages[0]").value("Table number already exists: 1"));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {0, -1})
    void shouldReturn422WhenNumberIsInvalid(Integer number) throws Exception {
        mockMvc.perform(post("/tables")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "number":%s,
                    "description":null,
                    "capacity":4
                }
                """.formatted(number == null ? "null" : number)))
            .andExpect(status().isUnprocessableContent());

        verifyNoInteractions(service);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void shouldReturn422WhenCapacityIsInvalid(Integer capacity) throws Exception {
        mockMvc.perform(post("/tables")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "number":1,
                    "description":null,
                    "capacity":%d
                }
                """.formatted(capacity)))
            .andExpect(status().isUnprocessableContent());

        verifyNoInteractions(service);
    }

    @Test
    void shouldReturn422WhenDescriptionExceeds100Characters() throws Exception {
        String description = "a".repeat(101);

        mockMvc.perform(post("/tables")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "number":1,
                    "description":"%s",
                    "capacity":4
                }
                """.formatted(description)))
            .andExpect(status().isUnprocessableContent());

        verifyNoInteractions(service);
    }

    @Test
    void shouldFindAllTables() throws Exception {
        List<TableResponse> response = List.of(
            new TableResponse(1L, 1, null, 4, TableStatus.FREE),
            new TableResponse(4L, 2, null, 2, TableStatus.OCCUPIED),
            new TableResponse(5L, 3, null, 4, TableStatus.FREE)
        );

        when(service.findAll()).thenReturn(response);

        mockMvc.perform(get("/tables"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[1].id").value(4L))
            .andExpect(jsonPath("$[1].number").value(2))
            .andExpect(jsonPath("$[1].status").value("OCCUPIED"));

        verify(service).findAll();
    }

    @Test
    void shouldReturnEmptyList() throws Exception {
        when(service.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/tables"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));

        verify(service).findAll();
    }

    @Test
    void shouldFindTableById() throws Exception {
        TableResponse response = new TableResponse(1L, 1, null, 2, TableStatus.INACTIVE);

        when(service.findById(anyLong())).thenReturn(response);

        mockMvc.perform(get("/tables/{id}", 1L))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1L))
            .andExpect(jsonPath("$.number").value(1))
            .andExpect(jsonPath("$.status").value("INACTIVE"));

        verify(service).findById(1L);
    }

    @Test
    void shouldReturn404WhenTableNoExists() throws Exception {
        doThrow(new ResourceNotFoundException("Table not found"))
            .when(service).findById(anyLong());

         mockMvc.perform(get("/tables/{id}", 1L))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.messages[0]").value("Table not found"));
    }

    @Test
    void shouldUpdateTableNumber() throws Exception {
        TableResponse response = new TableResponse(3L, 5, null, 6, TableStatus.FREE);

        when(service.update(anyLong(), any(TableRequest.class))).thenReturn(response);

        mockMvc.perform(put("/tables/{id}", 3L)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "number": 5,
                    "description": null,
                    "capacity": 6
                }
                """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(3L))
            .andExpect(jsonPath("$.number").value(5))
            .andExpect(jsonPath("$.status").value("FREE"));

        verify(service).update(3L, new TableRequest(5, null, 6));
    }

    @Test
    void shouldReturn409OnUpdateWhenNumberIsAlreadyInUse() throws Exception {
        doThrow(new ConflictException("Table number already exists: 5"))
            .when(service).update(anyLong(), any(TableRequest.class));

        mockMvc.perform(put("/tables/{id}", 3L)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "number": 5,
                    "description": null,
                    "capacity": 6
                }
                """))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.messages[0]").value("Table number already exists: 5"));
    }

    @Test
    void shouldReturn422WhenNumberIsInvalid() throws Exception {
        mockMvc.perform(put("/tables/{id}", 3L)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "number": 0,
                    "description": null,
                    "capacity": 4
                }
                """))
            .andExpect(status().isUnprocessableContent());     
    }

    @Test
    void shouldDeactivateTable() throws Exception {
        TableResponse response = new TableResponse(1L, 1, null, 2, TableStatus.INACTIVE);

        when(service.deactivate(anyLong())).thenReturn(response);

        mockMvc.perform(patch("/tables/{id}/deactivate", 1L))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("INACTIVE"));

        verify(service).deactivate(1L);
    }

    @Test
    void shouldActivateTable() throws Exception {
        TableResponse response = new TableResponse(1L, 1, null, 2, TableStatus.FREE);

        when(service.activate(anyLong())).thenReturn(response);

        mockMvc.perform(patch("/tables/{id}/activate", 1L))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("FREE"));

        verify(service).activate(1L);
    }

    @Test
    void shouldDeleteTable() throws Exception {
        mockMvc.perform(delete("/tables/{id}", 1L))
            .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }

    @Test
    void shouldReturn409WhenTableCannotBeDeleted() throws Exception {
        doThrow(
            new ConflictException("Table 1 has history and cannot be deleted; deactivate is instead"))
            .when(service).delete(anyLong());

        mockMvc.perform(delete("/tables/{id}", 1L))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.messages[0]")
                .value("Table 1 has history and cannot be deleted; deactivate is instead"));
    }
}