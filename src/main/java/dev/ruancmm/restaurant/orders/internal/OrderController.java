package dev.ruancmm.restaurant.orders.internal;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/orders", produces = MediaType.APPLICATION_JSON_VALUE)
class OrderController {

    private final OrderService service;

    OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    OrderResponse open(@RequestBody @Valid OrderRequest request) {
        return service.open(request);
    }

    @GetMapping
    @ResponseStatus(code = HttpStatus.OK)
    PagedModel<OrderResponse> list(Pageable pageable) {
        return new PagedModel<>(service.list(pageable));
    }

    @GetMapping("/{id}")
    @ResponseStatus(code = HttpStatus.OK)
    OrderResponse get(@PathVariable Long id) {
        return service.getById(id);
    }

    @PostMapping("/{orderId}/items")
    @ResponseStatus(code = HttpStatus.CREATED)
    OrderItemResponse addItem(
        @PathVariable Long orderId, 
        @RequestBody @Valid OrderItemRequest request
    ) {
        return service.addItem(orderId, request);
    }

    @GetMapping("/{orderId}/items")
    List<OrderItemResponse> listItems(@PathVariable Long orderId) {
        return service.listItems(orderId);
    }
}
