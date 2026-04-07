package com.restaurant.models;

public enum OrderStatus {
    CREATED("создан"),
    CONFIRMED("подтверждён"),
    PREPARED("готовится"),
    SERVED("подан"),
    CLOSED("закрыт");

    private final String value;

    OrderStatus(String value) {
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
