package dev.ruancmm.restaurant.tables.internal;

enum TableStatus {
    FREE, OCCUPIED, RESERVED, INACTIVE;

    boolean canTransitionTo(TableStatus next) {
        return switch(this) {
            case FREE -> true;
            case OCCUPIED -> next == FREE;
            case RESERVED -> next == OCCUPIED || next == FREE;
            case INACTIVE -> next == FREE;
        };
    }
}
