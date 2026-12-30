package dev.ruancmm.restaurant.products.internal;

import java.math.BigDecimal;
import java.util.List;

record MenuItemResponse( 
    String name, 
    String description, 
    BigDecimal price,
    Integer preparationTime
) {}

record MenuCategoryResponse(
    String name, 
    List<MenuItemResponse> items
) {}