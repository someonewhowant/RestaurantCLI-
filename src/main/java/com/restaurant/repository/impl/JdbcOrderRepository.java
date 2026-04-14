package com.restaurant.repository.impl;

import com.restaurant.entity.MenuItemEntity;
import com.restaurant.entity.OrderEntity;
import com.restaurant.entity.OrderEntity.OrderItemEntity;
import com.restaurant.entity.OrderStatusEntity;
import com.restaurant.repository.OrderRepository;

import java.sql.*;
import java.util.*;

public class JdbcOrderRepository implements OrderRepository {
    private final String url;
    private final List<MenuItemEntity> menuItems;

    public JdbcOrderRepository(String dbPath, List<MenuItemEntity> menuItems) {
        this.url = "jdbc:sqlite:" + dbPath;
        this.menuItems = menuItems;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    @Override
    public List<OrderEntity> findAll() {
        Map<String, OrderEntity> map = new HashMap<>();
        String sqlO = "SELECT * FROM orders";
        String sqlI = "SELECT * FROM order_items";
        try (Connection conn = connect();
             Statement stmtO = conn.createStatement();
             ResultSet rsO = stmtO.executeQuery(sqlO)) {
            while (rsO.next()) {
                OrderEntity o = new OrderEntity(rsO.getString("id"), rsO.getString("table_id"), rsO.getString("waiter_id"));
                o.setStatus(OrderStatusEntity.valueOf(rsO.getString("status")));
                o.setCreatedAt(rsO.getString("created_at"));
                o.setClosedAt(rsO.getString("closed_at"));
                o.setFinalTotal(rsO.getObject("final_total") != null ? rsO.getDouble("final_total") : null);
                map.put(o.getId(), o);
            }
            try (Statement stmtI = conn.createStatement(); ResultSet rsI = stmtI.executeQuery(sqlI)) {
                while (rsI.next()) {
                    OrderEntity o = map.get(rsI.getString("order_id"));
                    if (o != null) {
                        String menuItemId = rsI.getString("menu_item_id");
                        int qty = rsI.getInt("quantity");
                        MenuItemEntity item = menuItems.stream()
                                .filter(m -> m.getId().equals(menuItemId))
                                .findFirst()
                                .orElse(null);
                        if (item != null) {
                            o.addItem(item, qty);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Load orders error: " + e.getMessage());
        }
        return new ArrayList<>(map.values());
    }

    @Override
    public List<OrderEntity> findByStatus(OrderStatusEntity status) {
        return findAll().stream()
                .filter(o -> o.getStatus() == status)
                .toList();
    }

    @Override
    public Optional<OrderEntity> findById(String id) {
        String sqlO = "SELECT * FROM orders WHERE id = ?";
        String sqlI = "SELECT * FROM order_items WHERE order_id = ?";
        try (Connection conn = connect()) {
            try (PreparedStatement pstmtO = conn.prepareStatement(sqlO)) {
                pstmtO.setString(1, id);
                try (ResultSet rsO = pstmtO.executeQuery()) {
                    if (rsO.next()) {
                        OrderEntity o = new OrderEntity(rsO.getString("id"), rsO.getString("table_id"), rsO.getString("waiter_id"));
                        o.setStatus(OrderStatusEntity.valueOf(rsO.getString("status")));
                        o.setCreatedAt(rsO.getString("created_at"));
                        o.setClosedAt(rsO.getString("closed_at"));
                        o.setFinalTotal(rsO.getObject("final_total") != null ? rsO.getDouble("final_total") : null);

                        try (PreparedStatement pstmtI = conn.prepareStatement(sqlI)) {
                            pstmtI.setString(1, id);
                            try (ResultSet rsI = pstmtI.executeQuery()) {
                                while (rsI.next()) {
                                    String menuItemId = rsI.getString("menu_item_id");
                                    int qty = rsI.getInt("quantity");
                                    MenuItemEntity item = menuItems.stream()
                                            .filter(m -> m.getId().equals(menuItemId))
                                            .findFirst()
                                            .orElse(null);
                                    if (item != null) {
                                        o.addItem(item, qty);
                                    }
                                }
                            }
                        }
                        return Optional.of(o);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Find order by id error: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public void save(OrderEntity order) {
        String sqlO = "REPLACE INTO orders(id, table_id, waiter_id, status, total_price, created_at) VALUES(?, ?, ?, ?, ?, ?)";
        String sqlI = "REPLACE INTO order_items(order_id, menu_item_id, quantity) VALUES(?, ?, ?)";
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstmtO = conn.prepareStatement(sqlO);
                 PreparedStatement pstmtI = conn.prepareStatement(sqlI)) {
                pstmtO.setString(1, order.getId());
                pstmtO.setString(2, order.getTableId());
                pstmtO.setString(3, order.getWaiterId());
                pstmtO.setString(4, order.getStatus().name());
                pstmtO.setDouble(5, order.getTotalPrice());
                pstmtO.setString(6, order.getCreatedAt());
                pstmtO.executeUpdate();

                for (OrderItemEntity item : order.getItems()) {
                    pstmtI.setString(1, order.getId());
                    pstmtI.setString(2, item.getMenuItemId());
                    pstmtI.setInt(3, item.getQuantity());
                    pstmtI.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Save order error: " + e.getMessage());
        }
    }

    @Override
    public void saveAll(List<OrderEntity> orders) {
        String sqlO = "REPLACE INTO orders(id, table_id, waiter_id, status, total_price, created_at) VALUES(?, ?, ?, ?, ?, ?)";
        String sqlI = "REPLACE INTO order_items(order_id, menu_item_id, quantity) VALUES(?, ?, ?)";
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstmtO = conn.prepareStatement(sqlO);
                 PreparedStatement pstmtI = conn.prepareStatement(sqlI)) {
                for (OrderEntity o : orders) {
                    pstmtO.setString(1, o.getId());
                    pstmtO.setString(2, o.getTableId());
                    pstmtO.setString(3, o.getWaiterId());
                    pstmtO.setString(4, o.getStatus().name());
                    pstmtO.setDouble(5, o.getTotalPrice());
                    pstmtO.setString(6, o.getCreatedAt());
                    pstmtO.addBatch();
                    for (OrderItemEntity item : o.getItems()) {
                        pstmtI.setString(1, o.getId());
                        pstmtI.setString(2, item.getMenuItemId());
                        pstmtI.setInt(3, item.getQuantity());
                        pstmtI.addBatch();
                    }
                }
                pstmtO.executeBatch();
                pstmtI.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Save all orders error: " + e.getMessage());
        }
    }

    @Override
    public void deleteById(String id) {
        String sqlO = "DELETE FROM orders WHERE id = ?";
        String sqlI = "DELETE FROM order_items WHERE order_id = ?";
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstmtO = conn.prepareStatement(sqlO);
                 PreparedStatement pstmtI = conn.prepareStatement(sqlI)) {
                pstmtI.setString(1, id);
                pstmtI.executeUpdate();
                pstmtO.setString(1, id);
                pstmtO.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Delete order error: " + e.getMessage());
        }
    }

    @Override
    public boolean existsById(String id) {
        String sql = "SELECT 1 FROM orders WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Check order exists error: " + e.getMessage());
        }
        return false;
    }
}
