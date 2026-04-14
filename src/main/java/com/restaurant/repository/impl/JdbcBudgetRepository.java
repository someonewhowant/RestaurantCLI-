package com.restaurant.repository.impl;

import com.restaurant.entity.BudgetEntity.BudgetRecordEntity;
import com.restaurant.repository.BudgetRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcBudgetRepository implements BudgetRepository {
    private final String url;

    public JdbcBudgetRepository(String dbPath) {
        this.url = "jdbc:sqlite:" + dbPath;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    @Override
    public List<BudgetRecordEntity> findAll() {
        List<BudgetRecordEntity> list = new ArrayList<>();
        String sql = "SELECT * FROM budget ORDER BY date DESC";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                BudgetRecordEntity r = new BudgetRecordEntity(
                    rs.getString("id"),
                    rs.getString("type"),
                    rs.getString("description"),
                    rs.getDouble("amount"),
                    rs.getString("category")
                );
                r.setDate(rs.getString("date"));
                list.add(r);
            }
        } catch (SQLException e) {
            System.err.println("Find all budget records error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<BudgetRecordEntity> findByCategory(String category) {
        List<BudgetRecordEntity> list = new ArrayList<>();
        String sql = "SELECT * FROM budget WHERE category = ? ORDER BY date DESC";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, category);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    BudgetRecordEntity r = new BudgetRecordEntity(
                        rs.getString("id"),
                        rs.getString("type"),
                        rs.getString("description"),
                        rs.getDouble("amount"),
                        rs.getString("category")
                    );
                    r.setDate(rs.getString("date"));
                    list.add(r);
                }
            }
        } catch (SQLException e) {
            System.err.println("Find budget records by category error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public List<BudgetRecordEntity> findByDateRange(String startDate, String endDate) {
        List<BudgetRecordEntity> list = new ArrayList<>();
        String sql = "SELECT * FROM budget WHERE date BETWEEN ? AND ? ORDER BY date DESC";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, startDate);
            pstmt.setString(2, endDate);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    BudgetRecordEntity r = new BudgetRecordEntity(
                        rs.getString("id"),
                        rs.getString("type"),
                        rs.getString("description"),
                        rs.getDouble("amount"),
                        rs.getString("category")
                    );
                    r.setDate(rs.getString("date"));
                    list.add(r);
                }
            }
        } catch (SQLException e) {
            System.err.println("Find budget records by date range error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public void save(BudgetRecordEntity record) {
        String sql = "REPLACE INTO budget(id, type, description, amount, category, date) VALUES(?, ?, ?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, record.getId());
            pstmt.setString(2, record.getType());
            pstmt.setString(3, record.getDescription());
            pstmt.setDouble(4, record.getAmount());
            pstmt.setString(5, record.getCategory());
            pstmt.setString(6, record.getDate());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Save budget record error: " + e.getMessage());
        }
    }

    @Override
    public void saveAll(List<BudgetRecordEntity> records) {
        String sql = "REPLACE INTO budget(id, type, description, amount, category, date) VALUES(?, ?, ?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (BudgetRecordEntity r : records) {
                pstmt.setString(1, r.getId());
                pstmt.setString(2, r.getType());
                pstmt.setString(3, r.getDescription());
                pstmt.setDouble(4, r.getAmount());
                pstmt.setString(5, r.getCategory());
                pstmt.setString(6, r.getDate());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        } catch (SQLException e) {
            System.err.println("Save all budget records error: " + e.getMessage());
        }
    }

    @Override
    public void deleteById(String id) {
        String sql = "DELETE FROM budget WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Delete budget record error: " + e.getMessage());
        }
    }
}
