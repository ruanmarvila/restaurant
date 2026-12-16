package dev.ruancmm.restaurant.tables.internal;

public record TableResponse(
    Long id,
    Integer number,
    String description,
    Integer capacity,
    TableStatus status
) {

    public static TableResponse fromEntity(RestaurantTable table) {
        return new TableResponse(table.getId(),
         table.getNumber(), 
         table.getDescription(), 
         table.getCapacity(), 
         table.getStatus()
        );
    }
}
