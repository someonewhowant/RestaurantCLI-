// Тестирование модуля управления рецептами
const Restaurant = require('./Restaurant');

// Создаем экземпляр ресторана для тестирования
const restaurant = new Restaurant('Тестовый Ресторан');

console.log('=== Тестирование модуля управления рецептами ===\n');

// Тестируем создание рецепта
console.log('1. Создание рецепта:');
const recipe1 = restaurant.createRecipe('4', 'Цезарь', [
  { ingredientId: 'cabbage', quantity: 0.1 },
  { ingredientId: 'beet', quantity: 0.05 }
]);
console.log('Создан рецепт:', recipe1.dishName, 'ID:', recipe1.id);

// Тестируем получение рецепта
console.log('\n2. Получение рецепта:');
const retrievedRecipe = restaurant.getRecipe(recipe1.id);
console.log('Получен рецепт:', retrievedRecipe ? retrievedRecipe.dishName : 'Не найден');

// Тестируем получение рецепта по ID блюда
console.log('\n3. Получение рецепта по ID блюда:');
const recipeByDish = restaurant.getRecipeByDishId('4');
console.log('Рецепт для Цезаря:', recipeByDish ? recipeByDish.dishName : 'Не найден');

// Тестируем добавление ингредиента
console.log('\n4. Добавление ингредиента:');
const added = restaurant.addIngredientToRecipe(recipe1.id, 'potato', 0.2);
console.log('Ингредиент добавлен:', added);
const updatedRecipe = restaurant.getRecipe(recipe1.id);
console.log('Ингредиенты:', updatedRecipe.ingredients);

// Тестируем обновление количества ингредиента
console.log('\n5. Обновление количества ингредиента:');
const updated = restaurant.updateIngredientQuantityInRecipe(recipe1.id, 'potato', 0.3);
console.log('Количество обновлено:', updated);
const finalRecipe = restaurant.getRecipe(recipe1.id);
console.log('Обновленные ингредиенты:', finalRecipe.ingredients);

// Тестируем удаление ингредиента
console.log('\n6. Удаление ингредиента:');
const removed = restaurant.removeIngredientFromRecipe(recipe1.id, 'beet');
console.log('Ингредиент удален:', removed);
const recipeAfterRemoval = restaurant.getRecipe(recipe1.id);
console.log('Ингредиенты после удаления:', recipeAfterRemoval.ingredients);

// Тестируем проверку наличия рецепта
console.log('\n7. Проверка наличия рецепта:');
const hasRecipe = restaurant.hasRecipeForDish('4');
console.log('Рецепт для Цезаря существует:', hasRecipe);

// Тестируем получение ингредиентов
console.log('\n8. Получение ингредиентов рецепта:');
const ingredients = restaurant.getRecipeIngredients(recipe1.id);
console.log('Ингредиенты:', ingredients);

// Тестируем обновление рецепта
console.log('\n9. Обновление рецепта:');
const updatedRecipeResult = restaurant.updateRecipe(recipe1.id, { dishName: 'Цезарь обновленный' });
console.log('Рецепт обновлен:', updatedRecipeResult);
const updatedNameRecipe = restaurant.getRecipe(recipe1.id);
console.log('Новое название блюда:', updatedNameRecipe.dishName);

// Тестируем удаление рецепта
console.log('\n10. Удаление рецепта:');
const deleted = restaurant.deleteRecipe(recipe1.id);
console.log('Рецепт удален:', deleted);
const afterDelete = restaurant.getRecipe(recipe1.id);
console.log('Рецепт после удаления:', afterDelete);

console.log('\n=== Тестирование завершено ===');