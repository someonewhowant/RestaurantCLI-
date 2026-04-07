package com.restaurant.models;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

public class Recipe {
    private String id;
    private String dishId;
    private String dishName;
    private List<IngredientRequirement> ingredients;
    private String createdAt;
    private String updatedAt;

    public static class IngredientRequirement {
        private String ingredientId;
        private double quantity;

        public IngredientRequirement(String ingredientId, double quantity) {
            this.ingredientId = ingredientId;
            this.quantity = quantity;
        }

        public String getIngredientId() {
            return ingredientId;
        }

        public double getQuantity() {
            return quantity;
        }

        public void setQuantity(double quantity) {
            this.quantity = quantity;
        }
    }

    public Recipe(String id, String dishId, String dishName) {
        this(id, dishId, dishName, new ArrayList<>());
    }

    public Recipe(String id, String dishId, String dishName, List<IngredientRequirement> ingredients) {
        this.id = id;
        this.dishId = dishId;
        this.dishName = dishName;
        this.ingredients = ingredients;
        this.createdAt = LocalDateTime.now().toString();
        this.updatedAt = LocalDateTime.now().toString();
    }

    public String getId() {
        return id;
    }

    public String getDishId() {
        return dishId;
    }

    public String getDishName() {
        return dishName;
    }

    public List<IngredientRequirement> getIngredients() {
        return ingredients;
    }

    public boolean addIngredient(String ingredientId, double quantity) {
        for (IngredientRequirement req : ingredients) {
            if (req.getIngredientId().equals(ingredientId)) {
                req.setQuantity(req.getQuantity() + quantity);
                this.updatedAt = LocalDateTime.now().toString();
                return true;
            }
        }
        ingredients.add(new IngredientRequirement(ingredientId, quantity));
        this.updatedAt = LocalDateTime.now().toString();
        return true;
    }

    public boolean removeIngredient(String ingredientId) {
        boolean removed = ingredients.removeIf(req -> req.getIngredientId().equals(ingredientId));
        if (removed) {
            this.updatedAt = LocalDateTime.now().toString();
        }
        return removed;
    }

    public boolean updateIngredientQuantity(String ingredientId, double quantity) {
        for (IngredientRequirement req : ingredients) {
            if (req.getIngredientId().equals(ingredientId)) {
                req.setQuantity(quantity);
                this.updatedAt = LocalDateTime.now().toString();
                return true;
            }
        }
        return false;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}
