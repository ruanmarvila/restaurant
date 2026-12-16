package dev.ruancmm.restaurant.tables.internal;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.ruancmm.restaurant.core.ConflictException;
import dev.ruancmm.restaurant.core.ResourceNotFoundException;

@Service
public class TableService {

    private final RestaurantTableRepository repository;

    public TableService(RestaurantTableRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public TableResponse create(TableRequest request) {
        if (repository.existsByNumber(request.number())) {
            throw new ConflictException("Table number already exists: " + request.number());
        }
        RestaurantTable table = new RestaurantTable(
                request.number(), request.description(), request.capacity());
        return TableResponse.fromEntity(repository.save(table));
    }

    @Transactional(readOnly = true)
    public List<TableResponse> findAll() {
        return repository.findAll(Sort.by("number")).stream()
                .map(TableResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public TableResponse findById(Long id) {
        return repository.findById(id)
                .map(TableResponse::fromEntity)
                .orElseThrow(() -> new ResourceNotFoundException("Table not found: " + id));
    }
}
