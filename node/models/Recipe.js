// Модель рецепта блюда
class Recipe {
  /**
   * Конструктор для создания нового рецепта
   * @param {string} id - Уникальный идентификатор рецепта
   * @param {string} dishId - ID блюда, для которого предназначен рецепт
   * @param {string} dishName - Название блюда
   * @param {Array} ingredients - Список ингредиентов с количеством
   */
  constructor(id, dishId, dishName, ingredients = []) {
    this.id = id;
    this.dishId = dishId;
    this.dishName = dishName;
    this.ingredients = ingredients; // Массив объектов { ingredientId, quantity }
    this.createdAt = new Date().toISOString();
    this.updatedAt = new Date().toISOString();
  }

  /**
   * Добавляет ингредиент в рецепт
   * @param {string} ingredientId - ID ингредиента
   * @param {number} quantity - Количество ингредиента
   * @returns {boolean} - true, если ингредиент добавлен
   */
  addIngredient(ingredientId, quantity) {
    // Проверяем, существует ли уже такой ингредиент
    const existingIndex = this.ingredients.findIndex(ing => ing.ingredientId === ingredientId);
    
    if (existingIndex >= 0) {
      // Если ингредиент уже есть, обновляем количество
      this.ingredients[existingIndex].quantity += quantity;
    } else {
      // Добавляем новый ингредиент
      this.ingredients.push({ ingredientId, quantity });
    }
    
    this.updatedAt = new Date().toISOString();
    return true;
  }

  /**
   * Удаляет ингредиент из рецепта
   * @param {string} ingredientId - ID ингредиента для удаления
   * @returns {boolean} - true, если ингредиент удален
   */
  removeIngredient(ingredientId) {
    const initialLength = this.ingredients.length;
    this.ingredients = this.ingredients.filter(ing => ing.ingredientId !== ingredientId);
    if (this.ingredients.length < initialLength) {
      this.updatedAt = new Date().toISOString();
      return true;
    }
    return false;
  }

  /**
   * Обновляет количество ингредиента в рецепте
   * @param {string} ingredientId - ID ингредиента
   * @param {number} quantity - Новое количество
   * @returns {boolean} - true, если обновление прошло успешно
   */
  updateIngredientQuantity(ingredientId, quantity) {
    const index = this.ingredients.findIndex(ing => ing.ingredientId === ingredientId);
    if (index >= 0) {
      this.ingredients[index].quantity = quantity;
      this.updatedAt = new Date().toISOString();
      return true;
    }
    return false;
  }

  /**
   * Получает информацию об ингредиенте по ID
   * @param {string} ingredientId - ID ингредиента
   * @returns {object|null} - Информация об ингредиенте или null
   */
  getIngredient(ingredientId) {
    return this.ingredients.find(ing => ing.ingredientId === ingredientId) || null;
  }

  /**
   * Получает все ингредиенты рецепта
   * @returns {Array} - Массив ингредиентов
   */
  getAllIngredients() {
    return [...this.ingredients];
  }

  /**
   * Проверяет, содержит ли рецепт указанный ингредиент
   * @param {string} ingredientId - ID ингредиента
   * @returns {boolean} - true, если ингредиент содержится в рецепте
   */
  hasIngredient(ingredientId) {
    return this.ingredients.some(ing => ing.ingredientId === ingredientId);
  }

  /**
   * Преобразует объект в JSON
   * @returns {Object} - JSON представление объекта
   */
  toJSON() {
    return {
      id: this.id,
      dishId: this.dishId,
      dishName: this.dishName,
      ingredients: this.ingredients,
      createdAt: this.createdAt,
      updatedAt: this.updatedAt
    };
  }

  /**
   * Создает объект из JSON
   * @param {Object} data - Данные для восстановления
   * @returns {Recipe} - Новый объект Recipe
   */
  static fromJSON(data) {
    const recipe = new Recipe(data.id, data.dishId, data.dishName, data.ingredients);
    recipe.createdAt = data.createdAt;
    recipe.updatedAt = data.updatedAt;
    return recipe;
  }
}

module.exports = Recipe;