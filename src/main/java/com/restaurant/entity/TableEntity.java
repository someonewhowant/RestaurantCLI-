package com.restaurant.entity;

public class TableEntity {
    private String id;
    private int capacity;
    private TableStatusEntity status;

    public TableEntity(String id, int capacity) {
        this(id, capacity, TableStatusEntity.FREE);
    }

    public TableEntity(String id, int capacity, TableStatusEntity status) {
        this.id = id;
        this.capacity = capacity;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public int getCapacity() {
        return capacity;
    }

    public TableStatusEntity getStatus() {
        return status;
    }

    public void setStatus(TableStatusEntity status) {
        this.status = status;
    }
}
