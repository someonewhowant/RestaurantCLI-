package com.restaurant.db;

import java.sql.*;

public class DatabaseInitializer {
    private final String url;

    public DatabaseInitializer(String dbPath) {
        this.url = "jdbc:sqlite:" + dbPath;
        initialize();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    private void initialize() {
        String[] tables = {
            "CREATE TABLE IF NOT EXISTS menu (id TEXT PRIMARY KEY, name TEXT, price REAL)",
            "CREATE TABLE IF NOT EXISTS restaurant_tables (id TEXT PRIMARY KEY, capacity INTEGER, status TEXT)",
            "CREATE TABLE IF NOT EXISTS inventory (id TEXT PRIMARY KEY, name TEXT, unit TEXT, quantity REAL)",
            "CREATE TABLE IF NOT EXISTS staff (id TEXT PRIMARY KEY, name TEXT, role TEXT)",
            "CREATE TABLE IF NOT EXISTS budget (id TEXT PRIMARY KEY, type TEXT, description TEXT, amount REAL, category TEXT, date TEXT)",
            "CREATE TABLE IF NOT EXISTS recipes (id TEXT PRIMARY KEY, dish_id TEXT, dish_name TEXT, created_at TEXT, updated_at TEXT)",
            "CREATE TABLE IF NOT EXISTS recipe_ingredients (recipe_id TEXT, ingredient_id TEXT, quantity REAL, PRIMARY KEY(recipe_id, ingredient_id))",
            "CREATE TABLE IF NOT EXISTS orders (id TEXT PRIMARY KEY, table_id TEXT, waiter_id TEXT, status TEXT, total_price REAL, created_at TEXT, closed_at TEXT, final_total REAL)",
            "CREATE TABLE IF NOT EXISTS order_items (order_id TEXT, menu_item_id TEXT, quantity INTEGER, PRIMARY KEY(order_id, menu_item_id))"
        };
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            for (String tableSql : tables) {
                stmt.execute(tableSql);
            }
        } catch (SQLException e) {
            System.err.println("Database init error: " + e.getMessage());
        }
    }
}
