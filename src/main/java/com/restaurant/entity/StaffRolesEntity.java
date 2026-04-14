package com.restaurant.entity;

public enum StaffRolesEntity {
    WAITER("Официант"),
    CHEF("Повар"),
    MANAGER("Менеджер");

    private final String value;

    StaffRolesEntity(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
