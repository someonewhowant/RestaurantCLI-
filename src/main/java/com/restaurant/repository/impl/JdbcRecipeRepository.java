package com.restaurant.repository.impl;

import com.restaurant.entity.RecipeEntity;
import com.restaurant.entity.RecipeEntity.IngredientRequirementEntity;
import com.restaurant.repository.RecipeRepository;

import java.sql.*;
import java.util.*;

public class JdbcRecipeRepository implements RecipeRepository {
    private final String url;

    public JdbcRecipeRepository(String dbPath) {
        this.url = "jdbc:sqlite:" + dbPath;
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }

    @Override
    public List<RecipeEntity> findAll() {
        Map<String, RecipeEntity> map = new HashMap<>();
        String sqlR = "SELECT * FROM recipes";
        String sqlI = "SELECT * FROM recipe_ingredients";
        try (Connection conn = connect();
             Statement stmtR = conn.createStatement();
             ResultSet rsR = stmtR.executeQuery(sqlR)) {
            while (rsR.next()) {
                RecipeEntity r = new RecipeEntity(rsR.getString("id"), rsR.getString("dish_id"), rsR.getString("dish_name"));
                r.setCreatedAt(rsR.getString("created_at"));
                r.setUpdatedAt(rsR.getString("updated_at"));
                map.put(r.getId(), r);
            }
            try (Statement stmtI = conn.createStatement(); ResultSet rsI = stmtI.executeQuery(sqlI)) {
                while (rsI.next()) {
                    RecipeEntity r = map.get(rsI.getString("recipe_id"));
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

    @Override
    public Optional<RecipeEntity> findById(String id) {
        String sqlR = "SELECT * FROM recipes WHERE id = ?";
        String sqlI = "SELECT * FROM recipe_ingredients WHERE recipe_id = ?";
        try (Connection conn = connect()) {
            try (PreparedStatement pstmtR = conn.prepareStatement(sqlR)) {
                pstmtR.setString(1, id);
                try (ResultSet rsR = pstmtR.executeQuery()) {
                    if (rsR.next()) {
                        RecipeEntity r = new RecipeEntity(rsR.getString("id"), rsR.getString("dish_id"), rsR.getString("dish_name"));
                        r.setCreatedAt(rsR.getString("created_at"));
                        r.setUpdatedAt(rsR.getString("updated_at"));
                        
                        try (PreparedStatement pstmtI = conn.prepareStatement(sqlI)) {
                            pstmtI.setString(1, id);
                            try (ResultSet rsI = pstmtI.executeQuery()) {
                                while (rsI.next()) {
                                    r.addIngredient(rsI.getString("ingredient_id"), rsI.getDouble("quantity"));
                                }
                            }
                        }
                        return Optional.of(r);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Find recipe by id error: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public Optional<RecipeEntity> findByDishId(String dishId) {
        List<RecipeEntity> all = findAll();
        return all.stream()
                .filter(r -> r.getDishId().equals(dishId))
                .findFirst();
    }

    @Override
    public void save(RecipeEntity recipe) {
        String sqlR = "REPLACE INTO recipes(id, dish_id, dish_name, created_at, updated_at) VALUES(?, ?, ?, ?, ?)";
        String sqlI = "REPLACE INTO recipe_ingredients(recipe_id, ingredient_id, quantity) VALUES(?, ?, ?)";
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstmtR = conn.prepareStatement(sqlR);
                 PreparedStatement pstmtI = conn.prepareStatement(sqlI)) {
                pstmtR.setString(1, recipe.getId());
                pstmtR.setString(2, recipe.getDishId());
                pstmtR.setString(3, recipe.getDishName());
                pstmtR.setString(4, recipe.getCreatedAt());
                pstmtR.setString(5, recipe.getUpdatedAt());
                pstmtR.executeUpdate();
                
                for (IngredientRequirementEntity ir : recipe.getIngredients()) {
                    pstmtI.setString(1, recipe.getId());
                    pstmtI.setString(2, ir.getIngredientId());
                    pstmtI.setDouble(3, ir.getQuantity());
                    pstmtI.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Save recipe error: " + e.getMessage());
        }
    }

    @Override
    public void saveAll(List<RecipeEntity> recipes) {
        String sqlR = "REPLACE INTO recipes(id, dish_id, dish_name, created_at, updated_at) VALUES(?, ?, ?, ?, ?)";
        String sqlI = "REPLACE INTO recipe_ingredients(recipe_id, ingredient_id, quantity) VALUES(?, ?, ?)";
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstmtR = conn.prepareStatement(sqlR);
                 PreparedStatement pstmtI = conn.prepareStatement(sqlI)) {
                for (RecipeEntity r : recipes) {
                    pstmtR.setString(1, r.getId());
                    pstmtR.setString(2, r.getDishId());
                    pstmtR.setString(3, r.getDishName());
                    pstmtR.setString(4, r.getCreatedAt());
                    pstmtR.setString(5, r.getUpdatedAt());
                    pstmtR.addBatch();
                    for (IngredientRequirementEntity ir : r.getIngredients()) {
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
            System.err.println("Save all recipes error: " + e.getMessage());
        }
    }

    @Override
    public void deleteById(String id) {
        String sqlI = "DELETE FROM recipe_ingredients WHERE recipe_id = ?";
        String sqlR = "DELETE FROM recipes WHERE id = ?";
        try (Connection conn = connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstmtI = conn.prepareStatement(sqlI);
                 PreparedStatement pstmtR = conn.prepareStatement(sqlR)) {
                pstmtI.setString(1, id);
                pstmtI.executeUpdate();
                pstmtR.setString(1, id);
                pstmtR.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            System.err.println("Delete recipe error: " + e.getMessage());
        }
    }

    @Override
    public void deleteByDishId(String dishId) {
        findByDishId(dishId).ifPresent(r -> deleteById(r.getId()));
    }

    @Override
    public boolean existsById(String id) {
        String sql = "SELECT 1 FROM recipes WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Check recipe exists error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean existsByDishId(String dishId) {
        return findByDishId(dishId).isPresent();
    }
}
