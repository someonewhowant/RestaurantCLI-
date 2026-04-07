package com.restaurant.db;
import com.restaurant.models.*;
import java.sql.*;
import java.util.*;
public class DatabaseManager {
    private String url;
    public DatabaseManager(String dbPath) {
        this.url = "jdbc:sqlite:" + dbPath;
        initDatabase();
    }
    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }
    private void initDatabase() {
        String[] tables = {
            "CREATE TABLE IF NOT EXISTS menu (id TEXT PRIMARY KEY, name TEXT, price REAL)",
            "CREATE TABLE IF NOT EXISTS restaurant_tables (id TEXT PRIMARY KEY, capacity INTEGER, status TEXT)",
            "CREATE TABLE IF NOT EXISTS inventory (id TEXT PRIMARY KEY, name TEXT, unit TEXT, quantity REAL)",
            "CREATE TABLE IF NOT EXISTS staff (id TEXT PRIMARY KEY, name TEXT, role TEXT)",
            "CREATE TABLE IF NOT EXISTS budget (id TEXT PRIMARY KEY, type TEXT, description TEXT, amount REAL, category TEXT, date TEXT)",
            "CREATE TABLE IF NOT EXISTS recipes (id TEXT PRIMARY KEY, dish_id TEXT, dish_name TEXT, created_at TEXT, updated_at TEXT)",
            "CREATE TABLE IF NOT EXISTS recipe_ingredients (recipe_id TEXT, ingredient_id TEXT, quantity REAL, PRIMARY KEY(recipe_id, ingredient_id))",
            "CREATE TABLE IF NOT EXISTS orders (id TEXT PRIMARY KEY, table_id TEXT, waiter_id TEXT, status TEXT, total_price REAL, created_at TEXT)",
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
    public void saveMenu(List<MenuItem> menuItems) {
        String sql = "REPLACE INTO menu(id, name, price) VALUES(?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (MenuItem item : menuItems) {
                pstmt.setString(1, item.getId());
                pstmt.setString(2, item.getName());
                pstmt.setDouble(3, item.getPrice());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        } catch (SQLException e) {
            System.err.println("Save menu error: " + e.getMessage());
        }
    }
    public List<MenuItem> loadMenu() {
        List<MenuItem> list = new ArrayList<>();
        String sql = "SELECT * FROM menu";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new MenuItem(rs.getString("id"), rs.getString("name"), rs.getDouble("price")));
            }
        } catch (SQLException e) {
            System.err.println("Load menu error: " + e.getMessage());
        }
        return list;
    }
    public void saveTables(List<Table> tables) {
        String sql = "REPLACE INTO restaurant_tables(id, capacity, status) VALUES(?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (Table table : tables) {
                pstmt.setString(1, table.getId());
                pstmt.setInt(2, table.getCapacity());
                pstmt.setString(3, table.getStatus().name());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        } catch (SQLException e) {
            System.err.println("Save tables error: " + e.getMessage());
        }
    }
    public List<Table> loadTables() {
        List<Table> list = new ArrayList<>();
        String sql = "SELECT * FROM restaurant_tables";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Table t = new Table(rs.getString("id"), rs.getInt("capacity"));
                t.setStatus(TableStatus.valueOf(rs.getString("status")));
                list.add(t);
            }
        } catch (SQLException e) {
            System.err.println("Load tables error: " + e.getMessage());
        }
        return list;
    }
    public void saveInventory(Collection<InventoryItem> items) {
        String sql = "REPLACE INTO inventory(id, name, unit, quantity) VALUES(?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (InventoryItem item : items) {
                pstmt.setString(1, item.getId());
                pstmt.setString(2, item.getName());
                pstmt.setString(3, item.getUnit());
                pstmt.setDouble(4, item.getQuantity());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        } catch (SQLException e) {
            System.err.println("Save inventory error: " + e.getMessage());
        }
    }
    public List<InventoryItem> loadInventory() {
        List<InventoryItem> list = new ArrayList<>();
        String sql = "SELECT * FROM inventory";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new InventoryItem(rs.getString("id"), rs.getString("name"), rs.getString("unit"), rs.getDouble("quantity")));
            }
        } catch (SQLException e) {
            System.err.println("Load inventory error: " + e.getMessage());
        }
        return list;
    }
    public void saveStaff(Collection<Staff> staffMembers) {
        String sql = "REPLACE INTO staff(id, name, role) VALUES(?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (Staff s : staffMembers) {
                pstmt.setString(1, s.getId());
                pstmt.setString(2, s.getName());
                pstmt.setString(3, s.getRole());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        } catch (SQLException e) {
            System.err.println("Save staff error: " + e.getMessage());
        }
    }
    public void removeStaff(String id) {
        String sql = "DELETE FROM staff WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Remove staff error: " + e.getMessage());
        }
    }
    public List<Staff> loadStaff() {
        List<Staff> list = new ArrayList<>();
        String sql = "SELECT * FROM staff";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Staff(rs.getString("id"), rs.getString("name"), rs.getString("role")));
            }
        } catch (SQLException e) {
            System.err.println("Load staff error: " + e.getMessage());
        }
        return list;
    }
    public void saveBudget(List<Budget.BudgetRecord> records) {
        String sql = "REPLACE INTO budget(id, type, description, amount, category, date) VALUES(?, ?, ?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (Budget.BudgetRecord r : records) {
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
            System.err.println("Save budget error: " + e.getMessage());
        }
    }
    public List<Budget.BudgetRecord> loadBudget() {
        List<Budget.BudgetRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM budget";
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Budget.BudgetRecord r = new Budget.BudgetRecord(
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
            System.err.println("Load budget error: " + e.getMessage());
        }
        return list;
    }
    public void saveRecipes(Collection<Recipe> recipes) {
        String sqlR = "REPLACE INTO recipes(id, dish_id, dish_name, created_at, updated_at) VALUES(?, ?, ?, ?, ?)";
        String sqlI = "REPLACE INTO recipe_ingredients(recipe_id, ingredient_id, quantity) VALUES(?, ?, ?)";
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstmtR = conn.prepareStatement(sqlR);
                 PreparedStatement pstmtI = conn.prepareStatement(sqlI)) {
                for (Recipe r : recipes) {
                    pstmtR.setString(1, r.getId());
                    pstmtR.setString(2, r.getDishId());
                    pstmtR.setString(3, r.getDishName());
                    pstmtR.setString(4, r.getCreatedAt());
                    pstmtR.setString(5, r.getUpdatedAt());
                    pstmtR.addBatch();
                    for (Recipe.IngredientRequirement ir : r.getIngredients()) {
                        pstmtI.setString(1, r.getId());
                        pstmtI.setString(2, ir.getIngredientId());
                        pstmtI.setDouble(3, ir.getQuantity());
                        pstmtI.addBatch();
                    }
                }
                pstmtR.executeBatch();
                pstmtI.executeBatch();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Save recipes error: " + e.getMessage());
        }
    }
    public List<Recipe> loadRecipes() {
        Map<String, Recipe> map = new HashMap<>();
        String sqlR = "SELECT * FROM recipes";
        String sqlI = "SELECT * FROM recipe_ingredients";
        try (Connection conn = connect(); 
             Statement stmtR = conn.createStatement(); 
             ResultSet rsR = stmtR.executeQuery(sqlR)) {
            while (rsR.next()) {
                Recipe r = new Recipe(rsR.getString("id"), rsR.getString("dish_id"), rsR.getString("dish_name"));
                r.setCreatedAt(rsR.getString("created_at"));
                r.setUpdatedAt(rsR.getString("updated_at"));
                map.put(r.getId(), r);
            }
            try (Statement stmtI = conn.createStatement(); ResultSet rsI = stmtI.executeQuery(sqlI)) {
                while (rsI.next()) {
                    Recipe r = map.get(rsI.getString("recipe_id"));
                    if (r != null) {
                        r.addIngredient(rsI.getString("ingredient_id"), rsI.getDouble("quantity"));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Load recipes error: " + e.getMessage());
        }
        return new ArrayList<>(map.values());
    }
    public void saveOrders(Collection<Order> orders) {
        String sqlO = "REPLACE INTO orders(id, table_id, waiter_id, status, total_price, created_at) VALUES(?, ?, ?, ?, ?, ?)";
        String sqlI = "REPLACE INTO order_items(order_id, menu_item_id, quantity) VALUES(?, ?, ?)";
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstmtO = conn.prepareStatement(sqlO);
                 PreparedStatement pstmtI = conn.prepareStatement(sqlI)) {
                for (Order o : orders) {
                    pstmtO.setString(1, o.getId());
                    pstmtO.setString(2, o.getTableId());
                    pstmtO.setString(3, o.getWaiterId());
                    pstmtO.setString(4, o.getStatus().name());
                    pstmtO.setDouble(5, o.getTotalPrice());
                    pstmtO.setString(6, o.getCreatedAt().toString());
                    pstmtO.addBatch();
                    for (Order.OrderItem item : o.getItems()) {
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
            System.err.println("Save orders error: " + e.getMessage());
        }
    }
    public void removeOrder(String id) {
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
            System.err.println("Remove order error: " + e.getMessage());
        }
    }
    public List<Order> loadOrders(List<MenuItem> menu) {
        Map<String, Order> map = new HashMap<>();
        String sqlO = "SELECT * FROM orders";
        String sqlI = "SELECT * FROM order_items";
        try (Connection conn = connect(); 
             Statement stmtO = conn.createStatement(); 
             ResultSet rsO = stmtO.executeQuery(sqlO)) {
            while (rsO.next()) {
                Order o = new Order(rsO.getString("id"), rsO.getString("table_id"), rsO.getString("waiter_id"));
                o.setStatus(OrderStatus.valueOf(rsO.getString("status")));
                map.put(o.getId(), o);
            }
            try (Statement stmtI = conn.createStatement(); ResultSet rsI = stmtI.executeQuery(sqlI)) {
                while (rsI.next()) {
                    Order o = map.get(rsI.getString("order_id"));
                    if (o != null) {
                        String menuItemId = rsI.getString("menu_item_id");
                        int qty = rsI.getInt("quantity");
                        MenuItem item = menu.stream().filter(m -> m.getId().equals(menuItemId)).findFirst().orElse(null);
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
}
