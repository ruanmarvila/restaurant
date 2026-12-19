package dev.ruancmm.restaurant.orders.internal;

import java.util.Arrays;
import java.util.List;

enum OrderItemStatus {
    PENDING, IN_PREPARATION, READY, DELIVERED, CLOSED, CANCELED;

    boolean canTransitionTo(OrderItemStatus next) {
        return switch (this) {
            case PENDING -> next == IN_PREPARATION || next == CANCELED;
            case IN_PREPARATION -> next == READY || next == CANCELED;
            case READY -> next == DELIVERED;
            case DELIVERED -> next == CLOSED;
            case CLOSED, CANCELED -> false;
        };
    }

    boolean isFinal() {
        return switch (this) {
            case DELIVERED, CLOSED, CANCELED -> true;
            case PENDING, IN_PREPARATION, READY -> false;
        };
    }

    static List<OrderItemStatus> openStatus() {
        return Arrays.stream(values())
            .filter(s -> !s.isFinal())
            .toList();
    }
}