package dev.ruancmm.restaurant.tables.internal;

record TableResponse(
    Long id,
    Integer number,
    String description,
    Integer capacity,
    TableStatus status
) {

    static TableResponse fromEntity(RestaurantTable table) {
        return new TableResponse(
            table.getId(),
            table.getNumber(), 
            table.getDescription(), 
            table.getCapacity(), 
            table.getStatus()
        );
    }
}
