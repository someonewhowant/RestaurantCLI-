package com.restaurant.repository;

import com.restaurant.entity.RecipeEntity;
import java.util.List;
import java.util.Optional;

public interface RecipeRepository {
    List<RecipeEntity> findAll();
    Optional<RecipeEntity> findById(String id);
    Optional<RecipeEntity> findByDishId(String dishId);
    void save(RecipeEntity recipe);
    void saveAll(List<RecipeEntity> recipes);
    void deleteById(String id);
    void deleteByDishId(String dishId);
    boolean existsById(String id);
    boolean existsByDishId(String dishId);
}
