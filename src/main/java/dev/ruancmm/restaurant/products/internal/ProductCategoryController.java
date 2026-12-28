package dev.ruancmm.restaurant.products.internal;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/products/categories", produces = MediaType.APPLICATION_JSON_VALUE)
class ProductCategoryController {

    private final ProductCategoryService service;

    ProductCategoryController(ProductCategoryService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    ProductCategoryResponse register(@RequestBody @Valid ProductCategoryRequest request) {
        return service.register(request);
    }

    @GetMapping
    List<ProductCategoryResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    ProductCategoryResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    ProductCategoryResponse update(
        @PathVariable Long id, 
        @RequestBody @Valid ProductCategoryRequest request
    ) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/deactivate")
    ProductCategoryResponse deactivate(@PathVariable Long id) {
        return service.deactivate(id);
    }

    @PatchMapping("/{id}/activate")
    ProductCategoryResponse activate(@PathVariable Long id) {
        return service.activate(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(code = HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
