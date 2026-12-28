package dev.ruancmm.restaurant.products.internal;

import java.util.Collection;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.ruancmm.restaurant.core.ConflictException;
import dev.ruancmm.restaurant.core.ResourceNotFoundException;
import dev.ruancmm.restaurant.products.ProductApi;
import dev.ruancmm.restaurant.products.ProductSummary;


@Service 
class ProductService implements ProductApi {

    private final ProductRepository repository;
    private final ProductCategoryRepository categoryRepository;

    ProductService(ProductRepository repository, ProductCategoryRepository categoryRepository) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public ProductSummary getById(Long id) {
        return find(id).toSummary();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, ProductSummary> findAllByIds(Collection<Long> ids) {
        return repository.findAllById(ids).stream()
            .map(Product::toSummary)
            .collect(Collectors.toMap(ProductSummary::id, Function.identity()));
    }

    @Transactional
    ProductResponse register(ProductRequest request) {
        ProductCategory category = categoryRepository.findById(request.categoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Product product = new Product(
            category, 
            request.name(), 
            request.description(), 
            request.price(), 
            request.available(), 
            request.preparationTimeMinutes()
        );
        return ProductResponse.fromEntity(repository.save(product));
    }

    @Transactional(readOnly = true)
    Page<ProductResponse> list(Pageable pageable) {
        return repository.findAll(pageable).map(ProductResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    ProductResponse findById(Long id) {
        return ProductResponse.fromEntity(find(id));
    }

    @Transactional
    ProductResponse update(Long id, ProductRequest request) {
        Product product = find(id);
        ProductCategory category = categoryRepository.findById(request.categoryId())
            .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        
        product.update(
            category, 
            request.name(), 
            request.description(), 
            request.price(), 
            request.available(), 
            request.preparationTimeMinutes()
        );

        return ProductResponse.fromEntity(product);
    }

    @Transactional
    ProductResponse disable(Long id) {
        Product product = find(id);
        product.disable();
        return ProductResponse.fromEntity(product);
    }

    @Transactional
    ProductResponse enable(Long id) {
        Product product = find(id);
        product.enable();
        return ProductResponse.fromEntity(product);
    }

    @Transactional
    void delete(Long id) {
        Product product = find(id);
        try {
            repository.delete(product);
            repository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Product " + product.getName() + " has already been used. disable is instead.");
        }
    }

    private Product find(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Product not found"));
    }
}
