package dev.ruancmm.restaurant.products;

import java.util.Collection;
import java.util.Map;

public interface ProductApi {
    ProductSummary getById(Long id);
    Map<Long, ProductSummary> findAllByIds(Collection<Long> ids);
}
