package dev.ruancmm.restaurant.payments;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping(value = "/order/{orderId}/closing")
public class BillClosingController {

    private final BillClosingService service;

    public BillClosingController(BillClosingService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(code = HttpStatus.CREATED)
    public BillClosingResponse closeBill(
        @PathVariable Long orderId, 
        @RequestBody @Valid BillClosingRequest request
    ) {
        return service.closeBill(orderId, request);
    }

    @GetMapping
    public BillClosingResponse getClosedBill(@PathVariable Long orderId) {
        return service.getByOrderId(orderId);
    }

}
