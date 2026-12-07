package dev.ruancmm.restaurant.products;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.ruancmm.restaurant.core.exception.InactiveResourceException;
import dev.ruancmm.restaurant.core.exception.ResourceNotFoundException;


@Service 
public class ProductService {

    private final ProductRepository repository;
    private final ProductCategoryRepository categoryRepository;

    public ProductService(ProductRepository repository, ProductCategoryRepository categoryRepository) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
    }

    public ProductResponse register(ProductRequest request) {
        ProductCategory category = categoryRepository.findById(request.categoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Product product = request.toEntity(category);
        return ProductResponse.fromEntity(repository.save(product));
    }

    public Page<ProductResponse> list(Pageable pageable) {
        return repository.findAll(pageable).map(ProductResponse::fromEntity);
    }

    public ProductResponse getById(Long id) {
        return ProductResponse.fromEntity(repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found")));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
        ProductCategory category = categoryRepository.findById(request.categoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        if (!category.getActive()) {
            throw new InactiveResourceException("Category is inactive");
        }
        
        product.update(category, request.name(), request.description(), request.price(), request.available(), request.preparationTimeMinutes());

        return ProductResponse.fromEntity(product);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }
}
