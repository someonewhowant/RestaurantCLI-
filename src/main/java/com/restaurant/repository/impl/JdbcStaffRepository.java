package com.restaurant.repository.impl;

import com.restaurant.entity.StaffEntity;
import com.restaurant.repository.StaffRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class JdbcStaffRepository implements StaffRepository {
    private final String url;

    public JdbcStaffRepository(String dbPath) {
        this.url = "jdbc:sqlite:" + dbPath;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    @Override
    public List<StaffEntity> findAll() {
        List<StaffEntity> list = new ArrayList<>();
        String sql = "SELECT * FROM staff";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new StaffEntity(rs.getString("id"), rs.getString("name"), rs.getString("role")));
            }
        } catch (SQLException e) {
            System.err.println("Find all staff error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public Optional<StaffEntity> findById(String id) {
        String sql = "SELECT * FROM staff WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new StaffEntity(rs.getString("id"), rs.getString("name"), rs.getString("role")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Find staff by id error: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<StaffEntity> findByRole(String role) {
        List<StaffEntity> list = new ArrayList<>();
        String sql = "SELECT * FROM staff WHERE role = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, role);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new StaffEntity(rs.getString("id"), rs.getString("name"), rs.getString("role")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Find staff by role error: " + e.getMessage());
        }
        return list;
    }

    @Override
    public void save(StaffEntity staff) {
        String sql = "REPLACE INTO staff(id, name, role) VALUES(?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, staff.getId());
            pstmt.setString(2, staff.getName());
            pstmt.setString(3, staff.getRole());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Save staff error: " + e.getMessage());
        }
    }

    @Override
    public void saveAll(Collection<StaffEntity> staffList) {
        String sql = "REPLACE INTO staff(id, name, role) VALUES(?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (StaffEntity s : staffList) {
                pstmt.setString(1, s.getId());
                pstmt.setString(2, s.getName());
                pstmt.setString(3, s.getRole());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        } catch (SQLException e) {
            System.err.println("Save all staff error: " + e.getMessage());
        }
    }

    @Override
    public void deleteById(String id) {
        String sql = "DELETE FROM staff WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Delete staff error: " + e.getMessage());
        }
    }

    @Override
    public boolean existsById(String id) {
        String sql = "SELECT 1 FROM staff WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Check staff exists error: " + e.getMessage());
        }
        return false;
    }
}
