package com.restaurant.repository.impl;

import com.restaurant.entity.TableEntity;
import com.restaurant.entity.TableStatusEntity;
import com.restaurant.repository.TableRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcTableRepository implements TableRepository {
    private final String url;

    public JdbcTableRepository(String dbPath) {
        this.url = "jdbc:sqlite:" + dbPath;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    @Override
    public List<TableEntity> findAll() {
        List<TableEntity> list = new ArrayList<>();
        String sql = "SELECT * FROM restaurant_tables";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                TableEntity t = new TableEntity(rs.getString("id"), rs.getInt("capacity"));
                t.setStatus(TableStatusEntity.valueOf(rs.getString("status")));
                list.add(t);
            }
        } catch (SQLException e) {
            System.err.println("Find all tables error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public Optional<TableEntity> findById(String id) {
        String sql = "SELECT * FROM restaurant_tables WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    TableEntity t = new TableEntity(rs.getString("id"), rs.getInt("capacity"));
                    t.setStatus(TableStatusEntity.valueOf(rs.getString("status")));
                    return Optional.of(t);
                }
            }
        } catch (SQLException e) {
            System.err.println("Find table by id error: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<TableEntity> findByStatus(TableStatusEntity status) {
        List<TableEntity> list = new ArrayList<>();
        String sql = "SELECT * FROM restaurant_tables WHERE status = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status.name());
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    TableEntity t = new TableEntity(rs.getString("id"), rs.getInt("capacity"));
                    t.setStatus(TableStatusEntity.valueOf(rs.getString("status")));
                    list.add(t);
                }
            }
        } catch (SQLException e) {
            System.err.println("Find tables by status error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public void save(TableEntity table) {
        String sql = "REPLACE INTO restaurant_tables(id, capacity, status) VALUES(?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, table.getId());
            pstmt.setInt(2, table.getCapacity());
            pstmt.setString(3, table.getStatus().name());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Save table error: " + e.getMessage());
        }
    }

    @Override
    public void saveAll(List<TableEntity> tables) {
        String sql = "REPLACE INTO restaurant_tables(id, capacity, status) VALUES(?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (TableEntity table : tables) {
                pstmt.setString(1, table.getId());
                pstmt.setInt(2, table.getCapacity());
                pstmt.setString(3, table.getStatus().name());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        } catch (SQLException e) {
            System.err.println("Save all tables error: " + e.getMessage());
        }
    }

    @Override
    public void updateStatus(String tableId, TableStatusEntity status) {
        String sql = "UPDATE restaurant_tables SET status = ? WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status.name());
            pstmt.setString(2, tableId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Update table status error: " + e.getMessage());
        }
    }
}
