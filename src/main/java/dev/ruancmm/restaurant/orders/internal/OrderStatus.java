package dev.ruancmm.restaurant.orders.internal;

enum OrderStatus {
    OPEN, CLOSED, PAID, CANCELED;

     boolean canTransitionTo(OrderStatus next) {
        return switch (this) {
            case OPEN -> next == CLOSED || next == CANCELED;
            case CLOSED -> next == PAID;
            case PAID, CANCELED -> false;
        };
    }
}