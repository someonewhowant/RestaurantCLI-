package com.restaurant.repository.impl;

import com.restaurant.entity.InventoryItemEntity;
import com.restaurant.repository.InventoryRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class JdbcInventoryRepository implements InventoryRepository {
    private final String url;

    public JdbcInventoryRepository(String dbPath) {
        this.url = "jdbc:sqlite:" + dbPath;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    @Override
    public List<InventoryItemEntity> findAll() {
        List<InventoryItemEntity> list = new ArrayList<>();
        String sql = "SELECT * FROM inventory";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new InventoryItemEntity(rs.getString("id"), rs.getString("name"), rs.getString("unit"), rs.getDouble("quantity")));
            }
        } catch (SQLException e) {
            System.err.println("Find all inventory items error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public Optional<InventoryItemEntity> findById(String id) {
        String sql = "SELECT * FROM inventory WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new InventoryItemEntity(rs.getString("id"), rs.getString("name"), rs.getString("unit"), rs.getDouble("quantity")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Find inventory item by id error: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public void save(InventoryItemEntity item) {
        String sql = "REPLACE INTO inventory(id, name, unit, quantity) VALUES(?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, item.getId());
            pstmt.setString(2, item.getName());
            pstmt.setString(3, item.getUnit());
            pstmt.setDouble(4, item.getQuantity());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Save inventory item error: " + e.getMessage());
        }
    }

    @Override
    public void saveAll(Collection<InventoryItemEntity> items) {
        String sql = "REPLACE INTO inventory(id, name, unit, quantity) VALUES(?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (InventoryItemEntity item : items) {
                pstmt.setString(1, item.getId());
                pstmt.setString(2, item.getName());
                pstmt.setString(3, item.getUnit());
                pstmt.setDouble(4, item.getQuantity());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        } catch (SQLException e) {
            System.err.println("Save all inventory items error: " + e.getMessage());
        }
    }

    @Override
    public void deleteById(String id) {
        String sql = "DELETE FROM inventory WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Delete inventory item error: " + e.getMessage());
        }
    }

    @Override
    public boolean existsById(String id) {
        String sql = "SELECT 1 FROM inventory WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Check inventory item exists error: " + e.getMessage());
        }
        return false;
    }
}
