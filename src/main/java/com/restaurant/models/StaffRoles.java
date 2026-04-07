package com.restaurant.models;

public enum StaffRoles {
    WAITER("официант"),
    CHEF("повар"),
    MANAGER("менеджер");

    private final String value;

    StaffRoles(String value) {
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
