package dev.ruancmm.restaurant.products.internal;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.ruancmm.restaurant.core.ConflictException;
import dev.ruancmm.restaurant.core.ResourceNotFoundException;

@Service
class ProductCategoryService {

    private final ProductCategoryRepository repository;
    private final ProductRepository productRepository;

    ProductCategoryService(ProductCategoryRepository repository, ProductRepository productRepository) {
        this.repository = repository;
        this.productRepository = productRepository;
    }

    @Transactional
    ProductCategoryResponse register(ProductCategoryRequest request) {
        if (repository.existsByName(request.name())) {
            throw new ConflictException("Category name already exists: " + request.name());
        }

        ProductCategory category = new ProductCategory(request.name(), request.active());
        return ProductCategoryResponse.fromEntity(repository.save(category));        
    }

    @Transactional(readOnly = true)
    List<ProductCategoryResponse> list() {
        return repository.findAll()
            .stream()
            .map(ProductCategoryResponse::fromEntity)
            .toList();
    }

    @Transactional(readOnly = true)
    ProductCategoryResponse getById(Long id) {
        return ProductCategoryResponse.fromEntity(find(id));
    }

    @Transactional
    ProductCategoryResponse update(Long id, ProductCategoryRequest request) {
        ProductCategory category = find(id);
        if (repository.existsByNameAndIdNot(request.name(), id)) {
            throw new ConflictException("Category name already exists: " + request.name());
        }

        category.update(request.name(), request.active());
        return ProductCategoryResponse.fromEntity(category);
    }

    @Transactional
    ProductCategoryResponse deactivate(Long id) {
        ProductCategory category = find(id);
        category.deactivate();
        return ProductCategoryResponse.fromEntity(category);
    }

    @Transactional
    ProductCategoryResponse activate(Long id) {
        ProductCategory category = find(id);
        category.activate();
        return ProductCategoryResponse.fromEntity(category);
    }

    @Transactional
    void delete(Long id) {
        ProductCategory category = find(id);
        if (productRepository.existsByCategoryId(id)) {
            throw new ConflictException("Category " + category.getName() + " contains products. Move or delete the products, or deactivate category.");
        } 
        repository.delete(category);
    }

    private ProductCategory find(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }
    
}
