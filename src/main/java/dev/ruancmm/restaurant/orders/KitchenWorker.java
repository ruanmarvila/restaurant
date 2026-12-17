package dev.ruancmm.restaurant.orders;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.scheduling.annotation.Scheduled;

import dev.ruancmm.restaurant.tables.TableApi;

public class KitchenWorker {

    private final OrderItemRepository itemRepository;
    private final ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor();

    public KitchenWorker(OrderItemRepository itemRepository, TableApi tableApi) {
        this.itemRepository = itemRepository;
    }

    @Scheduled(fixedRate = 60000)
    public void verifyDelayedItems() {
        List<OrderItem> preparationItems = itemRepository.findItemWithOrderAndProduct(OrderItemStatus.IN_PREPARATION);

        for (OrderItem item : preparationItems) {
            executorService.submit(() -> verifyItem(item));
        }
    }

    private void verifyItem(OrderItem item) {
        if (item.getPreparationStartedAt() == null) {
            return;
        }

        Integer preparationTime = item.getProduct().getPreparationTimeMinutes();
        if (preparationTime == null || preparationTime <= 0) {
            return;
        }

        long minutes = Duration.between(item.getPreparationStartedAt(), Instant.now()).toMinutes();

        if (minutes > preparationTime) {
            System.out.println(
                """
                [KITCHEN WARNING]
                Delayed item:
                Order: %d
                Table: %d
                Product: %s
                Expect time: %d minutes
                Time in preparation: %d minutes
                """.formatted(
                    item.getOrder().getId(),
                    item.getOrder().getTableId(),
                    item.getProduct().getName(),
                    preparationTime,
                    minutes
                )
            );
        }
    }
}
