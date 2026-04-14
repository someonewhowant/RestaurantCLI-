package com.restaurant.service;

import com.restaurant.entity.InventoryItemEntity;
import com.restaurant.repository.InventoryRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class InventoryService {
    private final InventoryRepository inventoryRepository;

    public InventoryService(InventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    public List<InventoryItemEntity> getAllItems() {
        return inventoryRepository.findAll();
    }

    public Optional<InventoryItemEntity> getItemById(String id) {
        return inventoryRepository.findById(id);
    }

    public void addItem(InventoryItemEntity item) {
        inventoryRepository.save(item);
    }

    public void updateItemQuantity(String id, double quantity) {
        inventoryRepository.findById(id).ifPresent(item -> {
            item.setQuantity(quantity);
            inventoryRepository.save(item);
        });
    }

    public boolean restock(String ingredientId, double quantity) {
        if (quantity <= 0) return false;
        Optional<InventoryItemEntity> itemOpt = inventoryRepository.findById(ingredientId);
        if (itemOpt.isEmpty()) return false;

        InventoryItemEntity item = itemOpt.get();
        item.setQuantity(round(item.getQuantity() + quantity));
        inventoryRepository.save(item);
        return true;
    }

    public boolean deduct(String ingredientId, double quantity) {
        if (quantity <= 0) return false;
        Optional<InventoryItemEntity> itemOpt = inventoryRepository.findById(ingredientId);
        if (itemOpt.isEmpty()) return false;

        InventoryItemEntity item = itemOpt.get();
        if (round(item.getQuantity()) < round(quantity)) return false;

        item.setQuantity(round(item.getQuantity() - quantity));
        inventoryRepository.save(item);
        return true;
    }

    public boolean hasEnough(String ingredientId, double required) {
        return inventoryRepository.findById(ingredientId)
                .map(item -> round(item.getQuantity()) >= round(required))
                .orElse(false);
    }

    public double getQuantity(String ingredientId) {
        return inventoryRepository.findById(ingredientId)
                .map(InventoryItemEntity::getQuantity)
                .orElse(0.0);
    }

    public List<InventoryItemEntity> getLowStockItems(double threshold) {
        return getAllItems().stream()
                .filter(item -> item.getQuantity() <= threshold)
                .collect(Collectors.toList());
    }

    public List<InventoryItemEntity> getLowStockItems() {
        return getLowStockItems(5.0);
    }

    private double round(double num) {
        return Math.round(num * 1000.0) / 1000.0;
    }

    public void saveAll(Collection<InventoryItemEntity> items) {
        inventoryRepository.saveAll(items);
    }
}
