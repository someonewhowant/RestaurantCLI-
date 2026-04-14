package com.restaurant.entity;

import java.time.LocalDateTime;

public class StaffEntity {
    private String id;
    private String name;
    private String role;
    private String status;
    private String createdAt;

    public StaffEntity(String id, String name, String role) {
        this(id, name, role, "active");
    }

    public StaffEntity(String id, String name, String role, String status) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.status = status;
        this.createdAt = LocalDateTime.now().toString();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
