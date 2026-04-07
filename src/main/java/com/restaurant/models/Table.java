package com.restaurant.models;

public class Table {
    private String id;
    private int capacity;
    private TableStatus status;

    public Table(String id, int capacity) {
        this(id, capacity, TableStatus.FREE);
    }

    public Table(String id, int capacity, TableStatus status) {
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

    public TableStatus getStatus() {
        return status;
    }

    public void setStatus(TableStatus status) {
        this.status = status;
    }
}
