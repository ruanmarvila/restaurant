package dev.ruancmm.restaurant.tables;

import java.util.Collection;
import java.util.Map;

public interface TableApi {

    TableSummary getById(Long id);
    Map<Long, TableSummary> findAllByIds(Collection<Long> ids);
    void occupy(Long id);
    void release(Long id);
}
