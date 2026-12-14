package dev.ruancmm.restaurant.products;

public record ProductCategoryResponse(
    Long id,
    String name,
    Boolean active
) {

    public static ProductCategoryResponse fromEntity(ProductCategory category) {
        return new ProductCategoryResponse(
            category.getId(),
            category.getName(), 
            category.getActive()
        );
    }
}
