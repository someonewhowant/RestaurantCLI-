package com.restaurant.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class OrderEntity {
    private String id;
    private String tableId;
    private String waiterId;
    private List<OrderItemEntity> items;
    private OrderStatusEntity status;
    private String createdAt;
    private String closedAt;
    private Double finalTotal;

    public OrderEntity(String id, String tableId, String waiterId) {
        this.id = id;
        this.tableId = tableId;
        this.waiterId = waiterId;
        this.items = new ArrayList<>();
        this.status = OrderStatusEntity.CREATED;
        this.createdAt = LocalDateTime.now().toString();
    }

    public void addItem(MenuItemEntity menuItem, int quantity) {
        for (OrderItemEntity item : items) {
            if (item.getMenuItemId().equals(menuItem.getId())) {
                item.addQuantity(quantity);
                return;
            }
        }
        items.add(new OrderItemEntity(menuItem.getId(), menuItem.getName(), menuItem.getPrice(), quantity));
    }

    public double getTotalPrice() {
        return items.stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
    }

    public void close(double total) {
        this.status = OrderStatusEntity.CLOSED;
        this.closedAt = LocalDateTime.now().toString();
        this.finalTotal = total;
    }

    public String getId() {
        return id;
    }

    public String getTableId() {
        return tableId;
    }

    public String getWaiterId() {
        return waiterId;
    }

    public List<OrderItemEntity> getItems() {
        return items;
    }

    public OrderStatusEntity getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getClosedAt() {
        return closedAt;
    }

    public Double getFinalTotal() {
        return finalTotal;
    }

    public void setStatus(OrderStatusEntity status) {
        this.status = status;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public void setClosedAt(String closedAt) {
        this.closedAt = closedAt;
    }

    public void setFinalTotal(Double finalTotal) {
        this.finalTotal = finalTotal;
    }

    public static class OrderItemEntity {
        private String menuItemId;
        private String name;
        private double price;
        private int quantity;

        public OrderItemEntity(String menuItemId, String name, double price, int quantity) {
            this.menuItemId = menuItemId;
            this.name = name;
            this.price = price;
            this.quantity = quantity;
        }

        public String getMenuItemId() {
            return menuItemId;
        }

        public String getName() {
            return name;
        }

        public double getPrice() {
            return price;
        }

        public int getQuantity() {
            return quantity;
        }

        public void addQuantity(int quantity) {
            this.quantity += quantity;
        }
    }
}
