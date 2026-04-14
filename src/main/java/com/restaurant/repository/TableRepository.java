package com.restaurant.repository;

import com.restaurant.entity.TableEntity;
import com.restaurant.entity.TableStatusEntity;
import java.util.List;
import java.util.Optional;

public interface TableRepository {
    List<TableEntity> findAll();
    Optional<TableEntity> findById(String id);
    List<TableEntity> findByStatus(TableStatusEntity status);
    void save(TableEntity table);
    void saveAll(List<TableEntity> tables);
    void updateStatus(String tableId, TableStatusEntity status);
}
