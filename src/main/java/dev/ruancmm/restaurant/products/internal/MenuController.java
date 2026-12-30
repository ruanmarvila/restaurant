package dev.ruancmm.restaurant.products.internal;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/menu", produces = MediaType.APPLICATION_JSON_VALUE)
class MenuController {

    private final MenuService service;

    MenuController(MenuService service) {
        this.service = service;
    }

    @GetMapping
    List<MenuCategoryResponse> menu() {
        return service.menu();
    }
}
