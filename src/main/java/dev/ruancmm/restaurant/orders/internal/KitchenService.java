package dev.ruancmm.restaurant.orders.internal;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.ruancmm.restaurant.core.ResourceNotFoundException;
import dev.ruancmm.restaurant.products.ProductApi;
import dev.ruancmm.restaurant.products.ProductSummary;
import dev.ruancmm.restaurant.tables.TableApi;
import dev.ruancmm.restaurant.tables.TableSummary;

@Service
class KitchenService {

    private final OrderItemRepository itemRepository;
    private final TableApi tableApi;
    private final ProductApi productApi;

    KitchenService(OrderItemRepository itemRepository, TableApi tableApi, ProductApi productApi) {
        this.itemRepository = itemRepository;
        this.tableApi = tableApi;
        this.productApi = productApi;
    }

    @Transactional(readOnly = true)
    List<KitchenItemResponse> listPendingItems() {
        List<OrderItem> items = itemRepository.findByStatusOrderByIdAsc(OrderItemStatus.PENDING);
        if (items.isEmpty()) {
            return List.of();
        }
        return toResponse(items);
    }

    @Transactional(readOnly = true)
    List<KitchenItemResponse> listInPreparationItems() {
        List<OrderItem> items = itemRepository.findByStatusOrderByIdAsc(OrderItemStatus.IN_PREPARATION);
        if (items.isEmpty()) {
            return List.of();
        }
        return toResponse(items);
    }

    @Transactional 
    KitchenItemResponse changeStatus(Long itemId, OrderItemStatus next) {
        OrderItem item = itemRepository.findById(itemId)
            .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        item.changeStatus(next, Instant.now());

        TableSummary table = tableApi.getById(item.getOrder().getTableId());
        ProductSummary product = productApi.getById(item.getProductId());

        return KitchenItemResponse.fromEntity(item, table, product);
    }

    private List<KitchenItemResponse> toResponse(List<OrderItem> items) {
        Set<Long> tableIds = items.stream()
            .map(item -> item.getOrder().getTableId())
            .collect(Collectors.toSet());
        Map<Long, TableSummary> tables = tableApi.findAllByIds(tableIds);

        Set<Long> productIds = items.stream()
            .map(OrderItem::getProductId)
            .collect(Collectors.toSet());
        Map<Long, ProductSummary> products = productApi.findAllByIds(productIds);

        return items.stream()
            .map(item -> KitchenItemResponse.fromEntity(
                item, tables.get(item.getOrder().getTableId()), products.get(item.getProductId())))
            .toList();
    }
}