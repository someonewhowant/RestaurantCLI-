package com.restaurant.repository.impl;

import com.restaurant.entity.MenuItemEntity;
import com.restaurant.repository.MenuRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcMenuRepository implements MenuRepository {
    private final String url;

    public JdbcMenuRepository(String dbPath) {
        this.url = "jdbc:sqlite:" + dbPath;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    @Override
    public List<MenuItemEntity> findAll() {
        List<MenuItemEntity> list = new ArrayList<>();
        String sql = "SELECT * FROM menu";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new MenuItemEntity(rs.getString("id"), rs.getString("name"), rs.getDouble("price")));
            }
        } catch (SQLException e) {
            System.err.println("Find all menu items error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public Optional<MenuItemEntity> findById(String id) {
        String sql = "SELECT * FROM menu WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new MenuItemEntity(rs.getString("id"), rs.getString("name"), rs.getDouble("price")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Find menu item by id error: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public void save(MenuItemEntity menuItem) {
        String sql = "REPLACE INTO menu(id, name, price) VALUES(?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, menuItem.getId());
            pstmt.setString(2, menuItem.getName());
            pstmt.setDouble(3, menuItem.getPrice());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Save menu item error: " + e.getMessage());
        }
    }

    @Override
    public void saveAll(List<MenuItemEntity> menuItems) {
        String sql = "REPLACE INTO menu(id, name, price) VALUES(?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (MenuItemEntity item : menuItems) {
                pstmt.setString(1, item.getId());
                pstmt.setString(2, item.getName());
                pstmt.setDouble(3, item.getPrice());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        } catch (SQLException e) {
            System.err.println("Save all menu items error: " + e.getMessage());
        }
    }

    @Override
    public void deleteById(String id) {
        String sql = "DELETE FROM menu WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Delete menu item error: " + e.getMessage());
        }
    }

    @Override
    public boolean existsById(String id) {
        String sql = "SELECT 1 FROM menu WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Check menu item exists error: " + e.getMessage());
        }
        return false;
    }
}
