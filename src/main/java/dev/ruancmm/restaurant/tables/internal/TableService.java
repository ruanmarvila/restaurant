package dev.ruancmm.restaurant.tables.internal;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dev.ruancmm.restaurant.core.ConflictException;
import dev.ruancmm.restaurant.core.ResourceNotFoundException;
import dev.ruancmm.restaurant.tables.TableApi;
import dev.ruancmm.restaurant.tables.TableSummary;

@Service
class TableService implements TableApi {

    private final RestaurantTableRepository repository;

    TableService(RestaurantTableRepository repository) {
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public TableSummary getById(Long id) {
        return find(id).toSummary();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, TableSummary> findAllByIds(Collection<Long> ids) {
        return repository.findAllById(ids)
            .stream()
            .map(RestaurantTable::toSummary)
            .collect(Collectors.toMap(TableSummary::id, Function.identity()));
    }

    @Override
    @Transactional
    public void occupy(Long id) {
        find(id).occupy();
    }

    @Override
    @Transactional
    public void release(Long id) {
        find(id).release();
    }

    @Transactional
    TableResponse create(TableRequest request) {
        if (repository.existsByNumber(request.number())) {
            throw new ConflictException("Table number already exists: " + request.number());
        }
        RestaurantTable table = new RestaurantTable(
                request.number(), request.description(), request.capacity());
        return TableResponse.fromEntity(repository.save(table));
    }

    @Transactional(readOnly = true)
    List<TableResponse> findAll() {
        return repository.findAll(Sort.by("number")).stream()
                .map(TableResponse::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    TableResponse findById(Long id) {
        return TableResponse.fromEntity(find(id));
    }

    @Transactional
    TableResponse update(Long id, TableRequest request) {
        RestaurantTable table = find(id);
        if (repository.existsByNumberAndIdNot(request.number(), id)) {
            throw new ConflictException("Table number already exists: " + request.number());
        }
        table.update(request.number(), request.description(), request.capacity());
        return TableResponse.fromEntity(table);
    }

    @Transactional
    TableResponse deactivate(Long id) {
        RestaurantTable table = find(id);
        table.deactivate();
        return TableResponse.fromEntity(table);
    }

    @Transactional
    TableResponse activate(Long id) {
        RestaurantTable table = find(id);
        table.activate();
        return TableResponse.fromEntity(table);
    }

    @Transactional
    void delete(Long id) {
        RestaurantTable table = find(id);
        table.requireDeletable();
        try {
            repository.delete(table);
            repository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException(
                "Table " + table.getNumber() + 
                " has history and cannot be deleted; deactivate is instead"
            );
        }
    }

    private RestaurantTable find(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Table not found"));
    }
}