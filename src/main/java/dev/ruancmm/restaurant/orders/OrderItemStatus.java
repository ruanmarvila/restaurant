package dev.ruancmm.restaurant.orders;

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
}
