package dev.ruancmm.restaurant.products.internal;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/products/categories", produces = MediaType.APPLICATION_JSON_VALUE)
class ProductCategoryController {

    private final ProductCategoryService service;

    public ProductCategoryController(ProductCategoryService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public ProductCategoryResponse register(@RequestBody @Valid ProductCategoryRequest request) {
        return service.register(request);
    }

    @GetMapping
    public List<ProductCategoryResponse> list() {
        return service.list();
    }
}
