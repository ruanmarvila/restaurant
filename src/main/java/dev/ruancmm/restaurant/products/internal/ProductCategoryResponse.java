package dev.ruancmm.restaurant.products.internal;

record ProductCategoryResponse(
    Long id,
    String name,
    Boolean active
) {

    static ProductCategoryResponse fromEntity(ProductCategory category) {
        return new ProductCategoryResponse(
            category.getId(),
            category.getName(), 
            category.getActive()
        );
    }
}
