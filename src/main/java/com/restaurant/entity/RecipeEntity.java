package com.restaurant.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RecipeEntity {
    private String id;
    private String dishId;
    private String dishName;
    private List<IngredientRequirementEntity> ingredients;
    private String createdAt;
    private String updatedAt;

    public RecipeEntity(String id, String dishId, String dishName) {
        this(id, dishId, dishName, new ArrayList<>());
    }

    public RecipeEntity(String id, String dishId, String dishName, List<IngredientRequirementEntity> ingredients) {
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

    public List<IngredientRequirementEntity> getIngredients() {
        return ingredients;
    }

    public boolean addIngredient(String ingredientId, double quantity) {
        for (IngredientRequirementEntity req : ingredients) {
            if (req.getIngredientId().equals(ingredientId)) {
                req.setQuantity(req.getQuantity() + quantity);
                this.updatedAt = LocalDateTime.now().toString();
                return true;
            }
        }
        ingredients.add(new IngredientRequirementEntity(ingredientId, quantity));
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
        for (IngredientRequirementEntity req : ingredients) {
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

    public static class IngredientRequirementEntity {
        private String ingredientId;
        private double quantity;

        public IngredientRequirementEntity(String ingredientId, double quantity) {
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
}
