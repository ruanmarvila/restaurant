package dev.ruancmm.restaurant.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.jayway.jsonpath.JsonPath;

public class TestApi {

    private final MockMvc mockMvc;

    public TestApi(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    public ResultActions postTableJson(String json) throws Exception {
        return mockMvc.perform(post("/tables")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json));
    }

    public ResultActions postTable(int number) throws Exception {
        return postTableJson("""
            {"number": %d, "description": "Mesa", "capacity": 4} 
            """.formatted(number));
    }

    public long createTable(int number) throws Exception {
        return idOf(postTable(number).andExpect(status().isCreated()));
    }

    public ResultActions getTables() throws Exception {
        return mockMvc.perform(get("/tables"));
    }

    public ResultActions getTable(Long id) throws Exception {
        return mockMvc.perform(get("/tables/{id}", id));
    }

    public ResultActions deactivate(Long id) throws Exception {
        return mockMvc.perform(patch("/tables/{id}/deactivate", id));
    }

    public ResultActions activate(Long id) throws Exception {
        return mockMvc.perform(patch("/tables/{id}/activate", id));
    }

    public ResultActions deleteTable(Long id) throws Exception {
        return mockMvc.perform(delete("/tables/{id}", id));
    }

    public ResultActions postOrderJson(String json) throws Exception {
        return mockMvc.perform(post("/orders")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json));
    }

    public ResultActions postOrder(long tableId) throws Exception {
        return postOrderJson("""
            {"tableId": %d}
            """.formatted(tableId));
    }

    public long openOrder(long tableId) throws Exception {
        return idOf(postOrder(tableId).andExpect(status().isCreated()));
    }

    public ResultActions getOrder(long id) throws Exception {
        return mockMvc.perform(get("/orders/{id}", id));
    }

    public ResultActions postCategoryJson(String json) throws Exception {
        return mockMvc.perform(post("/products/categories")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json));
    }

    public ResultActions postCategory(String name) throws Exception {
        return postCategoryJson("""
            {"name": "%s", "active": true}
            """.formatted(name));
    }

    public long createCategory(String name) throws Exception {
        return idOf(postCategory(name).andExpect(status().isCreated()));
    }

    public ResultActions postProductJson(String json) throws Exception {
        return mockMvc.perform(post("/products")
            .contentType(MediaType.APPLICATION_JSON)
            .content(json));
    }

    public ResultActions postProduct(Long categoryId, String name, BigDecimal price) throws Exception {
        return postProductJson("""
            {
                "categoryId": %d,
                "name": "%s",
                "description": null, 
                "price": %f, 
                "available": true, 
                "preparationTimeMinutes": null
            }
            """.formatted(categoryId, name, price));
    }

    public long createProduct(Long categoryId, String name, BigDecimal price) throws Exception {
        return idOf(postProduct(categoryId, name, price).andExpect(status().isCreated()));
    }

    public ResultActions getProduct(Long id) throws Exception {
        return mockMvc.perform(get("/products/{id}", id));
    }

    public ResultActions patchProductJson(String json, Long id) throws Exception {
        return mockMvc.perform(put("/products/{id}", id)
            .contentType(MediaType.APPLICATION_JSON)
            .content(json));
    }

    public ResultActions patchProduct(Long id, Long categoryId, String name, BigDecimal price) throws Exception {
        return patchProductJson("""
            {
                "categoryId": %d,
                "name": "%s",
                "description": null, 
                "price": %f, 
                "available": true, 
                "preparationTimeMinutes": null
            }
            """.formatted(categoryId, name, price), id);
    }

    public long updateProduct(Long id, Long categoryId, String name, BigDecimal price) throws Exception {
        return idOf(patchProduct(id, categoryId, name, price).andExpect(status().isOk()));
    }

    public ResultActions postItemJson(String json, Long orderId) throws Exception {
        return mockMvc.perform(post("/orders/{orderId}/items", orderId)
            .contentType(MediaType.APPLICATION_JSON)
            .content(json));
    }

    public ResultActions postItem(Long orderId, Long productId, Integer quantity) throws Exception {
        return postItemJson("""
            {
                "productId": %d,
                "quantity": %d,
                "description": null
            }
            """.formatted(productId, quantity), orderId);
    }

    public long addItem(Long orderId, Long productId, Integer quantity) throws Exception {
        return idOf(postItem(orderId, productId, quantity).andExpect(status().isCreated()));
    }

    public ResultActions getItem(Long orderId) throws Exception {
        return mockMvc.perform(get("/orders/{orderId}/items", orderId));
    }

    public ResultActions listPendingItems() throws Exception {
        return mockMvc.perform(get("/kitchen/items/pendings"));
    }

    public ResultActions listPreparationItems() throws Exception {
        return mockMvc.perform(get("/kitchen/items/preparations"));
    }

    public ResultActions initPreparation(Long itemId) throws Exception {
        return mockMvc.perform(patch("/kitchen/items/{itemId}/start", itemId));
    }

    public ResultActions toReady(Long itemId) throws Exception {
        return mockMvc.perform(patch("/kitchen/items/{itemId}/ready", itemId));
    }

    public ResultActions toDelivered(Long itemId) throws Exception {
        return mockMvc.perform(patch("/kitchen/items/{itemId}/deliver", itemId));
    }

    public ResultActions toCanceled(Long itemId) throws Exception {
        return mockMvc.perform(patch("/kitchen/items/{itemId}/cancel", itemId));
    }

    public ResultActions postCloseBill(long orderId) throws Exception {
        return mockMvc.perform(post("/order/{orderId}/closing", orderId)
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                {
                    "serviceFee": 0,
                    "discount": 0
                }
                """));
    }

    public long closeBill(long orderId) throws Exception {
        return idOf(postCloseBill(orderId).andExpect(status().isCreated()));
    }

    public ResultActions postPay(long orderId, String method) throws Exception {
        return mockMvc.perform(post("/orders/{orderId}/payments", orderId)
            .param("method", method));
    }

    public long pay(long orderId, String method) throws Exception {
        return idOf(postPay(orderId, method).andExpect(status().isCreated()));
    }

    private long idOf(ResultActions result) throws Exception {
        String body = result.andReturn().getResponse().getContentAsString();
        return JsonPath.parse(body).read("$.id", Long.class);
    }
}
