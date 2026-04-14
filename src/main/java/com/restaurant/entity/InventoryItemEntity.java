package com.restaurant.entity;

import java.time.LocalDateTime;

public class InventoryItemEntity {
    private String id;
    private String name;
    private String unit;
    private double quantity;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public InventoryItemEntity(String id, String name, String unit, double quantity) {
        this.id = id;
        this.name = name;
        this.unit = unit;
        this.quantity = quantity;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getUnit() {
        return unit;
    }

    public double getQuantity() {
        return quantity;
    }

    public void setQuantity(double quantity) {
        this.quantity = quantity;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
