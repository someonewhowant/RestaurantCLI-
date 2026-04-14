package com.restaurant.repository;

import com.restaurant.entity.InventoryItemEntity;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface InventoryRepository {
    List<InventoryItemEntity> findAll();
    Optional<InventoryItemEntity> findById(String id);
    void save(InventoryItemEntity item);
    void saveAll(Collection<InventoryItemEntity> items);
    void deleteById(String id);
    boolean existsById(String id);
}
