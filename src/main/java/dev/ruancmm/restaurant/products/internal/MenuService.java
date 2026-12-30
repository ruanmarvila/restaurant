package dev.ruancmm.restaurant.products.internal;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class MenuService {

    private final ProductRepository repository;

    MenuService(ProductRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    List<MenuCategoryResponse> menu() {
        return repository.findOrderable().stream()
                .collect(Collectors.groupingBy(
                        p -> p.getCategory().getName(),
                        LinkedHashMap::new,
                        Collectors.mapping(Product::toMenuItem, Collectors.toList())))
                .entrySet().stream()
                .map(e -> new MenuCategoryResponse(e.getKey(), e.getValue()))
                .toList();
    }
}
