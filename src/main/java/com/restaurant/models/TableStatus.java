package com.restaurant.models;

public enum TableStatus {
    FREE("свободен"),
    OCCUPIED("занят");

    private final String value;

    TableStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}
