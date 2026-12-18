package dev.ruancmm.restaurant.orders;

public enum OrderStatus {
    OPEN, IN_PREPARATION, READY, DELIVERED, CLOSED, CANCELED;

    public boolean canTransitionTo(OrderStatus next) {
        return switch (this) {
            case OPEN -> next == IN_PREPARATION || next == CANCELED;
            case IN_PREPARATION -> next == READY || next == CANCELED;
            case READY -> next == DELIVERED;
            case DELIVERED -> next == CLOSED;
            case CLOSED, CANCELED -> false;
        };
    }
}
