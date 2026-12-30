package dev.ruancmm.restaurant.products.internal;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(MenuController.class)
class MenuControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private MenuService service;

    @Test
    void shouldListMenu() throws Exception {
        List<MenuCategoryResponse> response = List.of(
            new MenuCategoryResponse("Bebidas", List.of(
                new MenuItemResponse("Refrigerante", null, BigDecimal.TEN, null),
                new MenuItemResponse("Suco de Limão", null, BigDecimal.TEN, 5)
            )),
            new MenuCategoryResponse("Entradas", List.of(
                new MenuItemResponse("Batatas Fritas", "Porção de Batatas", BigDecimal.TEN, 15),
                new MenuItemResponse("Bolinhas de Queijo", null, BigDecimal.TEN, 20)
            )),
            new MenuCategoryResponse("Sobremesas", List.of(
                new MenuItemResponse("Mousse de Limão", "Serve 2 pessoas", BigDecimal.TEN, 20)
            ))
        );

        when(service.menu()).thenReturn(response);

        mockMvc.perform(get("/menu"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[0].name").value("Bebidas"))
                .andExpect(jsonPath("$[0].items[0].name").value("Refrigerante"))
                .andExpect(jsonPath("$[0].items[1].name").value("Suco de Limão"))
            .andExpect(jsonPath("$[1].name").value("Entradas"))
                .andExpect(jsonPath("$[1].items[0].name").value("Batatas Fritas"))
                .andExpect(jsonPath("$[1].items[1].name").value("Bolinhas de Queijo"))
            .andExpect(jsonPath("$[2].name").value("Sobremesas"))
                .andExpect(jsonPath("$[2].items[0].name").value("Mousse de Limão"));

        verify(service).menu();
    }
}
