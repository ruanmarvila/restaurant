package dev.ruancmm.restaurant.orders;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.ruancmm.restaurant.core.ResourceNotFoundException;
import dev.ruancmm.restaurant.tables.TableApi;
import dev.ruancmm.restaurant.tables.TableSummary;

@Service
public class KitchenService {

    private final OrderItemRepository itemRepository;
    private final TableApi tableApi;

    public KitchenService(OrderItemRepository itemRepository, TableApi tableApi) {
        this.itemRepository = itemRepository;
        this.tableApi = tableApi;
    }

    @Transactional(readOnly = true)
    public List<KitchenItemResponse> listPendingItems() {
        List<OrderItem> items = itemRepository.findByStatusOrderByIdAsc(OrderItemStatus.PENDING);
        return toResponse(items);
    }

    @Transactional(readOnly = true)
    public List<KitchenItemResponse> listInPreparationItems() {
        List<OrderItem> items = itemRepository.findByStatusOrderByIdAsc(OrderItemStatus.IN_PREPARATION);
        return toResponse(items);
    }

    @Transactional 
    public KitchenItemResponse changeStatus(Long itemId, OrderItemStatus next) {
        OrderItem item = itemRepository.findById(itemId)
            .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        item.changeStatus(next, Instant.now());

        TableSummary table = tableApi.getById(item.getOrder().getTableId());

        return KitchenItemResponse.fromEntity(item, table);
    }

    private List<KitchenItemResponse> toResponse(List<OrderItem> items) {
        Set<Long> tableIds = items.stream()
            .map(item -> item.getOrder().getTableId())
            .collect(Collectors.toSet());
        Map<Long, TableSummary> tables = tableApi.findAllByids(tableIds);
        return items.stream()
            .map(item -> KitchenItemResponse.fromEntity(item, tables.get(item.getOrder().getTableId())))
            .toList();
    }

}
