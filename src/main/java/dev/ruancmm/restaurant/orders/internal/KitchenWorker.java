package dev.ruancmm.restaurant.orders.internal;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import dev.ruancmm.restaurant.products.ProductApi;
import dev.ruancmm.restaurant.products.ProductSummary;
import dev.ruancmm.restaurant.tables.TableApi;
import dev.ruancmm.restaurant.tables.TableSummary;

@Component
class KitchenWorker {

    private static final Logger log = LoggerFactory.getLogger(KitchenWorker.class);

    private final OrderItemRepository itemRepository;
    private final TableApi tableApi;
    private final ProductApi productApi;

    KitchenWorker(OrderItemRepository itemRepository, TableApi tableApi, ProductApi productApi) {
        this.itemRepository = itemRepository;
        this.tableApi = tableApi;
        this.productApi = productApi;
    }

    @SuppressWarnings("null")
    @Scheduled(fixedRate = 60_000)
    void verifyDelayedItems() {
        List<OrderItem> items = itemRepository.findItemWithOrder(OrderItemStatus.IN_PREPARATION);
        if (items.isEmpty()) {
            return;
        }

        Map<Long, TableSummary> tables = tableApi.findAllByIds(
                items.stream().map(i -> i.getOrder().getTableId()).collect(Collectors.toSet()));
        Map<Long, ProductSummary> products = productApi.findAllByIds(
                items.stream().map(OrderItem::getProductId).collect(Collectors.toSet()));

        Instant now = Instant.now();
        for (OrderItem item : items) {
            ProductSummary product = products.get(item.getProductId());
            if (item.isDelayed(product.preparationTimeMinutes(), now)) {
                warn(item, tables.get(item.getOrder().getTableId()), product, now);
            }
        }
    }

    private void warn(OrderItem item, TableSummary table, ProductSummary product, Instant now) {
        log.warn("[KITCHEN] Delayed item: order={}, table={}, product={}, expected={} min, elapsed={} min",
                item.getOrder().getId(), table.number(), product.name(),
                product.preparationTimeMinutes(), item.minutesInPreparation(now));
    }
}