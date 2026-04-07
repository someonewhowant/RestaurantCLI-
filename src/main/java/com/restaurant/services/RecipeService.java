package com.restaurant.services;
import com.restaurant.models.Recipe;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.time.LocalDateTime;
public class RecipeService {
    private Map<String, Recipe> recipes;
    public RecipeService(Map<String, Recipe> recipes) {
        this.recipes = recipes;
    }
    public Recipe createRecipe(String dishId, String dishName, List<Recipe.IngredientRequirement> ingredients) {
        String id = "recipe-" + System.currentTimeMillis();
        Recipe recipe = new Recipe(id, dishId, dishName, ingredients);
        recipes.put(dishId, recipe); 
        return recipe;
    }
    public Recipe getRecipe(String id) {
        for (Recipe r : recipes.values()) {
            if (r.getId().equals(id)) return r;
        }
        return null;
    }
    public List<Recipe> getAllRecipes() {
        return new ArrayList<>(recipes.values());
    }
    public Recipe getRecipeByDishId(String dishId) {
        return recipes.get(dishId);
    }
    public boolean updateRecipe(String dishId, List<Recipe.IngredientRequirement> ingredients) {
        Recipe recipe = recipes.get(dishId);
        if (recipe == null) return false;
        recipe.getIngredients().clear();
        recipe.getIngredients().addAll(ingredients);
        recipe.setUpdatedAt(LocalDateTime.now().toString());
        return true;
    }
    public boolean deleteRecipe(String dishId) {
        return recipes.remove(dishId) != null;
    }
    public boolean addIngredientToRecipe(String dishId, String ingredientId, double quantity) {
        Recipe recipe = recipes.get(dishId);
        if (recipe == null) return false;
        return recipe.addIngredient(ingredientId, quantity);
    }
    public boolean removeIngredientFromRecipe(String dishId, String ingredientId) {
        Recipe recipe = recipes.get(dishId);
        if (recipe == null) return false;
        return recipe.removeIngredient(ingredientId);
    }
    public boolean updateIngredientQuantityInRecipe(String dishId, String ingredientId, double quantity) {
        Recipe recipe = recipes.get(dishId);
        if (recipe == null) return false;
        return recipe.updateIngredientQuantity(ingredientId, quantity);
    }
    public boolean hasRecipeForDish(String dishId) {
        return recipes.containsKey(dishId);
    }
    public List<Recipe.IngredientRequirement> getRecipeIngredients(String dishId) {
        Recipe recipe = recipes.get(dishId);
        if (recipe == null) return null;
        return recipe.getIngredients();
    }
}
