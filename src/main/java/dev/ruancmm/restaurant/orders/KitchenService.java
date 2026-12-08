package dev.ruancmm.restaurant.orders;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.ruancmm.restaurant.core.exception.ResourceNotFoundException;

@Service
public class KitchenService {

    private final OrderItemRepository itemRepository;

    public KitchenService(OrderItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public List<KitchenItemResponse> listPendingItems() {
        return itemRepository.findByStatusOrderByIdAsc(OrderItemStatus.PENDING)
            .stream()
            .map(KitchenItemResponse::fromEntity)
            .toList();
    }

    public List<KitchenItemResponse> listInPreparationItems() {
        return itemRepository.findByStatusOrderByIdAsc(OrderItemStatus.IN_PREPARATION)
            .stream()
            .map(KitchenItemResponse::fromEntity)
            .toList();
    }

    @Transactional 
    public KitchenItemResponse changeStatus(Long itemId, OrderItemStatus next) {
        OrderItem item = itemRepository.findById(itemId)
            .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        item.changeStatus(next, Instant.now());

        return KitchenItemResponse.fromEntity(item);
    }

}
