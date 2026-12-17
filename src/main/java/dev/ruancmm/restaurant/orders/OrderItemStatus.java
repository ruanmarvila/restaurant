package dev.ruancmm.restaurant.orders;

import java.util.Arrays;
import java.util.List;

public enum OrderItemStatus {
    PENDING, IN_PREPARATION, READY, DELIVERED, CLOSED, CANCELED;

    public boolean canTransitionTo(OrderItemStatus next) {
        return switch (this) {
            case PENDING -> next == IN_PREPARATION || next == CANCELED;
            case IN_PREPARATION -> next == READY || next == CANCELED;
            case READY -> next == DELIVERED;
            case DELIVERED -> next == CLOSED;
            case CLOSED, CANCELED -> false;
        };
    }

    public boolean isFinal() {
        return switch (this) {
            case DELIVERED, CLOSED, CANCELED -> true;
            case PENDING, IN_PREPARATION, READY -> false;
        };
    }

    public static List<OrderItemStatus> openStatus() {
        return Arrays.stream(values())
            .filter(s -> !s.isFinal())
            .toList();
    }
}
