package com.restaurant.models;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Inventory {
    private Map<String, InventoryItem> items;

    public Inventory() {
        this.items = new HashMap<>();
    }

    private double round(double num) {
        return Math.round(num * 1000.0) / 1000.0;
    }

    public void addOrUpdate(InventoryItem item) {
        InventoryItem existing = items.get(item.getId());
        if (existing != null) {
            existing.setQuantity(round(existing.getQuantity() + item.getQuantity()));
        } else {
            item.setQuantity(round(item.getQuantity()));
            items.put(item.getId(), item);
        }
    }

    public boolean restock(String ingredientId, double quantity) {
        if (quantity <= 0) return false;
        InventoryItem item = items.get(ingredientId);
        if (item == null) return false;
        
        item.setQuantity(round(item.getQuantity() + quantity));
        return true;
    }

    public boolean deduct(String ingredientId, double quantity) {
        if (quantity <= 0) return false;
        InventoryItem item = items.get(ingredientId);
        if (item == null || round(item.getQuantity()) < round(quantity)) return false;
        
        item.setQuantity(round(item.getQuantity() - quantity));
        return true;
    }

    public boolean hasEnough(String ingredientId, double required) {
        InventoryItem item = items.get(ingredientId);
        return item != null && round(item.getQuantity()) >= round(required);
    }

    public double getQuantity(String ingredientId) {
        InventoryItem item = items.get(ingredientId);
        return item != null ? item.getQuantity() : 0;
    }

    public InventoryItem getItem(String ingredientId) {
        return items.get(ingredientId);
    }

    public Collection<InventoryItem> getAllItems() {
        return items.values();
    }

    public List<InventoryItem> getLowStockItems(double threshold) {
        return getAllItems().stream()
                .filter(item -> item.getQuantity() <= threshold)
                .collect(Collectors.toList());
    }

    public List<InventoryItem> getLowStockItems() {
        return getLowStockItems(5.0);
    }
}
