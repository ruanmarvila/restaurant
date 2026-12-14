package dev.ruancmm.restaurant.products;

import java.util.List;

import org.springframework.stereotype.Service;

import dev.ruancmm.restaurant.core.exception.ConflictException;

@Service
public class ProductCategoryService {

    private final ProductCategoryRepository repository;

    public ProductCategoryService(ProductCategoryRepository repository) {
        this.repository = repository;
    }

    public ProductCategoryResponse register(ProductCategoryRequest request) {
        if (repository.existsByName(request.name())) {
            throw new ConflictException("Category name already exists: " + request.name());
        }

        ProductCategory category = new ProductCategory(request.name(), request.active());
        return ProductCategoryResponse.fromEntity(repository.save(category));        
    }

    public List<ProductCategoryResponse> list() {
        return repository.findAll()
            .stream()
            .map(ProductCategoryResponse::fromEntity)
            .toList();
    }
    
}
