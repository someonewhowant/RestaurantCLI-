// Сервис управления рецептами
const Recipe = require('../models/Recipe');

class RecipeService {
  /**
   * Конструктор сервиса управления рецептами
   * @param {Map} recipes - Map для хранения рецептов
   */
  constructor(recipes = new Map()) {
    this.recipes = recipes;
  }

  /**
   * Создает новый рецепт
   * @param {string} dishId - ID блюда
   * @param {string} dishName - Название блюда
   * @param {Array} ingredients - Список ингредиентов
   * @returns {Recipe} - Созданный рецепт
   */
  createRecipe(dishId, dishName, ingredients = []) {
    const id = `recipe-${Date.now()}`;
    const recipe = new Recipe(id, dishId, dishName, ingredients);
    this.recipes.set(id, recipe);
    return recipe;
  }

  /**
   * Получает рецепт по ID
   * @param {string} id - ID рецепта
   * @returns {Recipe|null} - Рецепт или null, если не найден
   */
  getRecipe(id) {
    return this.recipes.get(id) || null;
  }

  /**
   * Получает все рецепты
   * @returns {Array} - Массив всех рецептов
   */
  getAllRecipes() {
    return Array.from(this.recipes.values());
  }

  /**
   * Получает рецепт по ID блюда
   * @param {string} dishId - ID блюда
   * @returns {Recipe|null} - Рецепт или null, если не найден
   */
  getRecipeByDishId(dishId) {
    for (const recipe of this.recipes.values()) {
      if (recipe.dishId === dishId) {
        return recipe;
      }
    }
    return null;
  }

  /**
   * Обновляет рецепт
   * @param {string} id - ID рецепта
   * @param {Object} updates - Объект с полями для обновления
   * @returns {boolean} - true, если обновление прошло успешно
   */
  updateRecipe(id, updates) {
    const recipe = this.getRecipe(id);
    if (!recipe) return false;

    // Обновляем поля, если они переданы
    if (updates.dishName !== undefined) {
      recipe.dishName = updates.dishName;
    }
    if (updates.ingredients !== undefined) {
      recipe.ingredients = updates.ingredients;
    }
    
    recipe.updatedAt = new Date().toISOString();
    return true;
  }

  /**
   * Удаляет рецепт
   * @param {string} id - ID рецепта
   * @returns {boolean} - true, если удаление прошло успешно
   */
  deleteRecipe(id) {
    return this.recipes.delete(id);
  }

  /**
   * Добавляет ингредиент в рецепт
   * @param {string} recipeId - ID рецепта
   * @param {string} ingredientId - ID ингредиента
   * @param {number} quantity - Количество ингредиента
   * @returns {boolean} - true, если добавление прошло успешно
   */
  addIngredientToRecipe(recipeId, ingredientId, quantity) {
    const recipe = this.getRecipe(recipeId);
    if (!recipe) return false;
    
    return recipe.addIngredient(ingredientId, quantity);
  }

  /**
   * Удаляет ингредиент из рецепта
   * @param {string} recipeId - ID рецепта
   * @param {string} ingredientId - ID ингредиента
   * @returns {boolean} - true, если удаление прошло успешно
   */
  removeIngredientFromRecipe(recipeId, ingredientId) {
    const recipe = this.getRecipe(recipeId);
    if (!recipe) return false;
    
    return recipe.removeIngredient(ingredientId);
  }

  /**
   * Обновляет количество ингредиента в рецепте
   * @param {string} recipeId - ID рецепта
   * @param {string} ingredientId - ID ингредиента
   * @param {number} quantity - Новое количество
   * @returns {boolean} - true, если обновление прошло успешно
   */
  updateIngredientQuantityInRecipe(recipeId, ingredientId, quantity) {
    const recipe = this.getRecipe(recipeId);
    if (!recipe) return false;
    
    return recipe.updateIngredientQuantity(ingredientId, quantity);
  }

  /**
   * Проверяет, существует ли рецепт для указанного блюда
   * @param {string} dishId - ID блюда
   * @returns {boolean} - true, если рецепт существует
   */
  hasRecipeForDish(dishId) {
    return this.getRecipeByDishId(dishId) !== null;
  }

  /**
   * Получает список ингредиентов для рецепта
   * @param {string} recipeId - ID рецепта
   * @returns {Array|null} - Массив ингредиентов или null, если рецепт не найден
   */
  getRecipeIngredients(recipeId) {
    const recipe = this.getRecipe(recipeId);
    if (!recipe) return null;
    
    return recipe.getAllIngredients();
  }

  /**
   * Преобразует сервис в JSON
   * @returns {Object} - JSON представление сервиса
   */
  toJSON() {
    return {
      recipes: Array.from(this.recipes.values()).map(r => r.toJSON())
    };
  }

  /**
   * Создает сервис из JSON
   * @param {Object} data - Данные для восстановления
   * @returns {RecipeService} - Новый объект RecipeService
   */
  static fromJSON(data) {
    const service = new RecipeService();
    if (data.recipes) {
      data.recipes.forEach(recipeData => {
        const recipe = Recipe.fromJSON(recipeData);
        service.recipes.set(recipe.id, recipe);
      });
    }
    return service;
  }
}

module.exports = RecipeService;