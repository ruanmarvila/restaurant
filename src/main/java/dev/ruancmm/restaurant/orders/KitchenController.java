package dev.ruancmm.restaurant.orders;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/kitchen", produces = MediaType.APPLICATION_JSON_VALUE)
public class KitchenController {

    private final KitchenService service;

    public KitchenController(KitchenService service) {
        this.service = service;
    }

    @GetMapping("/items/pendings")
    public List<KitchenItemResponse> listPendingItems() {
        return service.listPendingItems();
    }

    @GetMapping("/items/preparations")
    public List<KitchenItemResponse> listInPreparationsItems() {
        return service.listInPreparationItems();
    }

    @PatchMapping("/items/{itemId}/start")
    public KitchenItemResponse initPreparation(@PathVariable Long itemId) {
        return service.changeStatus(itemId, OrderItemStatus.IN_PREPARATION);
    }

    @PatchMapping("/items/{itemId}/ready")
    public KitchenItemResponse toReady(@PathVariable Long itemId) {
        return service.changeStatus(itemId, OrderItemStatus.READY);
    }
    
    @PatchMapping("/items/{itemId}/deliver")
    public KitchenItemResponse toDelivered(@PathVariable Long itemId) {
        return service.changeStatus(itemId, OrderItemStatus.DELIVERED);
    }

    @PatchMapping("/items/{itemId}/cancel")
    public KitchenItemResponse toCanceled(@PathVariable Long itemId) {
        return service.changeStatus(itemId, OrderItemStatus.CANCELED);
    }
}
