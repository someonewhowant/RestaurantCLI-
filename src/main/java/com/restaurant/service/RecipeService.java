package com.restaurant.service;

import com.restaurant.entity.RecipeEntity;
import com.restaurant.entity.RecipeEntity.IngredientRequirementEntity;
import com.restaurant.repository.RecipeRepository;

import java.util.List;
import java.util.Optional;

public class RecipeService {
    private final RecipeRepository recipeRepository;

    public RecipeService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    public RecipeEntity createRecipe(String dishId, String dishName, List<IngredientRequirementEntity> ingredients) {
        String id = "recipe-" + System.currentTimeMillis();
        RecipeEntity recipe = new RecipeEntity(id, dishId, dishName, ingredients);
        recipeRepository.save(recipe);
        return recipe;
    }

    public Optional<RecipeEntity> getRecipeById(String id) {
        return recipeRepository.findById(id);
    }

    public List<RecipeEntity> getAllRecipes() {
        return recipeRepository.findAll();
    }

    public Optional<RecipeEntity> getRecipeByDishId(String dishId) {
        return recipeRepository.findByDishId(dishId);
    }

    public boolean updateRecipe(String dishId, List<IngredientRequirementEntity> ingredients) {
        Optional<RecipeEntity> recipeOpt = recipeRepository.findByDishId(dishId);
        if (recipeOpt.isEmpty()) return false;
        
        RecipeEntity recipe = recipeOpt.get();
        recipe.getIngredients().clear();
        recipe.getIngredients().addAll(ingredients);
        recipeRepository.save(recipe);
        return true;
    }

    public boolean deleteRecipe(String dishId) {
        if (recipeRepository.existsByDishId(dishId)) {
            recipeRepository.deleteByDishId(dishId);
            return true;
        }
        return false;
    }

    public boolean addIngredientToRecipe(String dishId, String ingredientId, double quantity) {
        Optional<RecipeEntity> recipeOpt = recipeRepository.findByDishId(dishId);
        if (recipeOpt.isEmpty()) return false;
        
        RecipeEntity recipe = recipeOpt.get();
        recipe.addIngredient(ingredientId, quantity);
        recipeRepository.save(recipe);
        return true;
    }

    public boolean removeIngredientFromRecipe(String dishId, String ingredientId) {
        Optional<RecipeEntity> recipeOpt = recipeRepository.findByDishId(dishId);
        if (recipeOpt.isEmpty()) return false;
        
        RecipeEntity recipe = recipeOpt.get();
        recipe.removeIngredient(ingredientId);
        recipeRepository.save(recipe);
        return true;
    }

    public boolean updateIngredientQuantityInRecipe(String dishId, String ingredientId, double quantity) {
        Optional<RecipeEntity> recipeOpt = recipeRepository.findByDishId(dishId);
        if (recipeOpt.isEmpty()) return false;
        
        RecipeEntity recipe = recipeOpt.get();
        recipe.updateIngredientQuantity(ingredientId, quantity);
        recipeRepository.save(recipe);
        return true;
    }

    public boolean hasRecipeForDish(String dishId) {
        return recipeRepository.existsByDishId(dishId);
    }

    public List<IngredientRequirementEntity> getRecipeIngredients(String dishId) {
        return recipeRepository.findByDishId(dishId)
                .map(RecipeEntity::getIngredients)
                .orElse(null);
    }

    public void saveAllRecipes() {
        recipeRepository.saveAll(recipeRepository.findAll());
    }
}
