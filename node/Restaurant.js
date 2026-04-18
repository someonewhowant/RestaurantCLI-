// Импортируем библиотеку 'chalk' для стилизации вывода в консоли.
const chalk = require('chalk');
// Импортируем классы моделей.
const Order = require('./models/Order');     // Модель заказа.
const Table = require('./models/Table');     // Модель столика.
const Inventory = require('./models/Inventory'); // Модель склада.
const Staff = require('./models/Staff');     // Модель персонала.
const Budget = require('./models/Budget');   // Модель бюджета.
const Recipe = require('./models/Recipe');   // Модель рецепта.
const RecipeService = require('./services/recipeService'); // Сервис управления рецептами.

// Импортируем константы и перечисления из файла конфигурации.
const {
  TableStatus,   // Статусы столиков.
  OrderStatus,   // Статусы заказов.
  StaffRoles,    // Роли персонала.
  ACTIVE_FILE,   // Путь к файлу активных заказов.
  HISTORY_FILE,  // Путь к файлу истории продаж.
  INVENTORY_FILE,// Путь к файлу склада.
  STAFF_FILE     // Путь к файлу персонала.
} = require('./config');

// Импортируем функции для работы с файлами JSON.
const { loadJSON, saveJSON, appendToJSON } = require('./services/fileService');

// Объявляем класс `Restaurant`, который инкапсулирует всю бизнес-логику приложения.
class Restaurant {
  /**
   * Конструктор для создания нового экземпляра ресторана.
   * @param {string} name - Название ресторана.
   */
  constructor(name) {
    // Устанавливаем название ресторана.
    this.name = name;
    // Инициализируем массив для хранения пунктов меню.
    this.menu = [];
    // Инициализируем массив для хранения столиков.
    this.tables = [];
    // Используем Map для хранения активных заказов по их ID.
    this.orders = new Map();
    // Используем Map для хранения рецептов блюд по их ID.
    this.recipes = new Map();
    // Создаем экземпляр класса Inventory для управления складом.
    this.inventory = new Inventory();
    // Используем Map для хранения персонала по их ID.
    this.staff = new Map();
    // Создаем экземпляр класса Budget для управления бюджетом.
    this.budget = new Budget();
    // Создаем экземпляр класса RecipeService для управления рецептами.
    this.recipeService = new RecipeService(this.recipes);

    // Инициализируем ресторан демонстрационными данными.
    this.initDemoData();
    // Загружаем сохраненное состояние из файлов.
    this.loadState();
  }

  /**
   * Инициализирует ресторан демонстрационными данными (меню, столики, инвентарь, рецепты).
   */
  initDemoData() {
    // Определяем пункты меню.
    this.menu = [
      { id: '1', name: 'Борщ', price: 120 },
      { id: '2', name: 'Котлета по-киевски', price: 250 },
      { id: '3', name: 'Компот', price: 50 },
      { id: '4', name: 'Цезарь', price: 180 },
      { id: '5', name: 'Паста карбонара', price: 220 },
    ];

    // Определяем столики ресторана.
    this.tables = [
      new Table('t1', 4), // Столик t1 на 4 человека.
      new Table('t2', 2), // Столик t2 на 2 человека.
      new Table('t3', 6), // Столик t3 на 6 человек.
      new Table('t4', 4), // Столик t4 на 4 человека.
    ];

    // Если склад пуст, добавляем начальные ингредиенты.
    if (this.inventory.getAllItems().length === 0) {
      this.inventory.addOrUpdate({ id: 'beef', name: 'Говядина', unit: 'кг', quantity: 15 });
      this.inventory.addOrUpdate({ id: 'potato', name: 'Картофель', unit: 'кг', quantity: 40 });
      this.inventory.addOrUpdate({ id: 'beet', name: 'Свёкла', unit: 'кг', quantity: 8 });
      this.inventory.addOrUpdate({ id: 'cabbage', name: 'Капуста', unit: 'кг', quantity: 12 });
      this.inventory.addOrUpdate({ id: 'flour', name: 'Мука', unit: 'кг', quantity: 10 });
    }

    // Создаем рецепты с помощью сервиса управления рецептами
    this.recipeService.createRecipe('1', 'Борщ', [
      { ingredientId: 'beet', quantity: 0.3 },
      { ingredientId: 'potato', quantity: 0.4 },
      { ingredientId: 'cabbage', quantity: 0.2 },
    ]);

    this.recipeService.createRecipe('2', 'Котлета по-киевски', [
      { ingredientId: 'beef', quantity: 0.25 },
      { ingredientId: 'flour', quantity: 0.05 },
    ]);

    this.recipeService.createRecipe('3', 'Компот', [
      { ingredientId: 'beet', quantity: 0.3 },
      { ingredientId: 'potato', quantity: 0.4 },
      { ingredientId: 'cabbage', quantity: 0.2 },
    ]);
  }
  
  /**
   * Загружает сохраненное состояние ресторана из файлов.
   */
  loadState() {
    this.loadInventory();    // Загружаем состояние склада.
    this.loadStaff();        // Загружаем данные о персонале.
    this.loadActiveOrders(); // Загружаем активные заказы.
    this.loadBudget();       // Загружаем данные о бюджете.
    this.loadRecipes();      // Загружаем данные о рецептах.
  }

  /**
   * Создает новый заказ для указанного столика и официанта.
   * @param {string} tableId - ID столика.
   * @param {string|null} waiterId - ID официанта.
   * @returns {Order|null} - Созданный объект заказа или null, если столик недоступен.
   */
  createOrder(tableId, waiterId) {
    // Находим столик по ID.
    const table = this.tables.find(t => t.id === tableId);
    // Если столик не найден или он уже занят, возвращаем null.
    if (!table || table.status !== TableStatus.FREE) return null;
    
    // Меняем статус столика на "занят".
    table.status = TableStatus.OCCUPIED;
    // Создаем новый заказ с уникальным ID.
    const order = new Order(`order-${Date.now()}`, tableId, waiterId);
    // Добавляем заказ в Map активных заказов.
    this.orders.set(order.id, order);
    // Сохраняем обновленный список активных заказов.
    this.saveActiveOrders();
    // Возвращаем созданный заказ.
    return order;
  }

  /**
   * Добавляет нового сотрудника в штат.
   * @param {string} name - Имя сотрудника.
   * @param {string} role - Роль сотрудника (используется StaffRoles).
   * @returns {Staff} - Созданный объект сотрудника.
   */
  addStaff(name, role) {
    // Генерируем уникальный ID для сотрудника.
    const id = `staff-${Date.now()}`;
    // Создаем новый экземпляр класса Staff.
    const staffMember = new Staff(id, name, role);
    // Добавляем сотрудника в Map персонала.
    this.staff.set(id, staffMember);
    // Сохраняем обновленный список персонала.
    this.saveStaff();
    // Возвращаем нового сотрудника.
    return staffMember;
  }

  /**
   * Добавляет блюдо в существующий заказ.
   * @param {string} orderId - ID заказа.
   * @param {string} menuItemId - ID блюда из меню.
   * @param {number} [quantity=1] - Количество порций.
   * @returns {boolean} - true, если блюдо добавлено, false в противном случае.
   */
  addItemToOrder(orderId, menuItemId, quantity = 1) {
    // Находим заказ и пункт меню.
    const order = this.orders.get(orderId);
    const menuItem = this.menu.find(m => m.id === menuItemId);
    // Если заказ или блюдо не найдены, возвращаем false.
    if (!order || !menuItem) return false;

    // Получаем рецепт для данного блюда.
    const recipe = this.recipes.get(menuItemId);
    if (recipe) {
      // Для каждого ингредиента в рецепте проверяем наличие на складе.
      for (const req of recipe.ingredients) {
        // Если ингредиента недостаточно, выводим предупреждение.
        if (!this.inventory.hasEnough(req.ingredientId, req.quantity * quantity)) {
          console.log(chalk.yellow(`
⚠ ВНИМАНИЕ: Недостаточно ${req.ingredientId}. Склад: ${this.inventory.getQuantity(req.ingredientId)}`));
          console.log(chalk.gray('  (Вы можете добавить блюдо, но закрыть заказ не получится без Restock)\\n'));
        }
      }
    }

    // Добавляем блюдо в заказ.
    order.addItem(menuItem, quantity);
    // Сохраняем обновленный список активных заказов.
    this.saveActiveOrders();
    return true;
  }

  /**
   * Закрывает заказ, списывает ингредиенты и освобождает столик.
   * @param {string} orderId - ID заказа.
   * @returns {number} - Итоговая сумма заказа, или 0, если заказ не может быть закрыт.
   */
  closeOrder(orderId) {
    // Находим заказ.
    const order = this.orders.get(orderId);
    // Если заказ не найден, возвращаем 0.
    if (!order) return 0;

    // Инициализируем объект для хранения общего количества необходимых ингредиентов.
    const totalIngredientsNeeded = {};
    // Проходим по всем позициям в заказе.
    order.items.forEach(item => {
      // Получаем рецепт для каждой позиции.
      const recipe = this.recipes.get(item.menuItemId);
      if (recipe) {
        // Суммируем необходимое количество каждого ингредиента.
        recipe.ingredients.forEach(req => {
          const currentNeeded = totalIngredientsNeeded[req.ingredientId] || 0;
          totalIngredientsNeeded[req.ingredientId] = currentNeeded + (req.quantity * item.quantity);
        });
      }
    });

    // Проверяем, достаточно ли всех ингредиентов на складе.
    for (const [ingId, qtyNeeded] of Object.entries(totalIngredientsNeeded)) {
      if (!this.inventory.hasEnough(ingId, qtyNeeded)) {
        // Если какого-то ингредиента не хватает, выводим ошибку и не закрываем заказ.
        const item = this.inventory.getItem(ingId);
        const name = item ? item.name : ingId;
        console.log(chalk.red(`
 ⛔ ОШИБКА ЗАКРЫТИЯ: Не хватает ингредиента "${name}".`));
        console.log(`   Требуется: ${chalk.bold(qtyNeeded)}, На складе: ${chalk.bold(this.inventory.getQuantity(ingId))}\\n`);
        return 0;
      }
    }

    // Списываем все необходимые ингредиенты со склада.
    for (const [ingId, qtyNeeded] of Object.entries(totalIngredientsNeeded)) {
      this.inventory.deduct(ingId, qtyNeeded);
    }

    // Находим столик и освобождаем его.
    const table = this.tables.find(t => t.id === order.tableId);
    if (table) table.status = TableStatus.FREE;

    // Рассчитываем итоговую сумму заказа.
    const total = order.getTotalPrice();
    // Закрываем заказ (устанавливаем статус, время закрытия, итоговую сумму).
    order.close(total);
    
    // Добавляем заказ в историю продаж.
    this.appendToHistory(order);
    // Удаляем заказ из списка активных.
    this.orders.delete(orderId);
    
    // Сохраняем обновленные активные заказы и инвентарь.
    this.saveActiveOrders();
    this.saveInventory();
    
    // Добавляем доход в бюджет
    this.budget.addIncome(`Заказ ${orderId}`, total, 'Продажи');

    // Возвращаем итоговую сумму.
    return total;
  }

  /**
   * Возвращает статистику продаж за сегодняшний день.
   * @returns {object} - Объект со статистикой (дата, количество заказов, общая выручка, топ-блюда).
   */
  getTodaySalesStats() {
    // Получаем текущую дату в формате 'YYYY-MM-DD'.
    const today = new Date().toISOString().split('T')[0];
    // Загружаем всю историю продаж.
    const history = this.loadHistory();

    let total = 0, count = 0; // Инициализируем общую выручку и количество заказов.
    const itemsSold = {}; // Объект для подсчета проданных блюд.

    // Проходим по каждому заказу в истории.
    history.forEach(o => {
      // Если заказ закрыт и дата закрытия совпадает с сегодняшней.
      if (o.closedAt && o.closedAt.startsWith(today)) {
        total += o.finalTotal || 0; // Добавляем итоговую сумму к выручке.
        count++; // Увеличиваем счетчик заказов.
        // Суммируем количество проданных единиц каждого блюда.
        o.items.forEach(item => {
          itemsSold[item.name] = (itemsSold[item.name] || 0) + item.quantity;
        });
      }
    });

    // Определяем топ-5 самых продаваемых блюд.
    const topItems = Object.entries(itemsSold)
      .sort((a, b) => b[1] - a[1]) // Сортируем по количеству по убыванию.
      .slice(0, 5); // Берем первые 5.

    return { date: today, orders: count, total, topItems };
  }

  /**
   * Возвращает отчет по рецептам блюд с информацией об ингредиентах.
   * @returns {Array} - Массив объектов отчетов по блюдам.
   */
  getRecipeReport() {
    const report = []; // Инициализируем массив для отчета.
    // Проходим по каждому рецепту.
    this.recipes.forEach((recipe, dishId) => {
      // Находим соответствующее блюдо в меню.
      const dish = this.menu.find(m => m.id === dishId);
      if (!dish) return; // Если блюдо не найдено, пропускаем.

      // Для каждого ингредиента в рецепте получаем его название, ID, количество и единицу измерения.
      const ingredientsInfo = recipe.ingredients.map(ing => {
        const item = this.inventory.getItem(ing.ingredientId);
        return {
          name: item ? item.name : ing.ingredientId, // Название ингредиента или его ID.
          id: ing.ingredientId,
          qty: ing.quantity,
          unit: item ? item.unit : '' // Единица измерения или пустая строка.
        };
      });

      // Добавляем информацию о блюде и его ингредиентах в отчет.
      report.push({
        dishName: dish.name,
        ingredients: ingredientsInfo
      });
    });
    return report;
  }

  /**
   * Сохраняет текущие активные заказы в файл.
   */
  saveActiveOrders() {
    // Преобразуем Map заказов в массив простых объектов (JSON-формат).
    const data = Array.from(this.orders.values()).map(o => o.toJSON());
    // Сохраняем массив в файл.
    saveJSON(ACTIVE_FILE, data);
  }

  /**
   * Загружает активные заказы из файла.
   */
  loadActiveOrders() {
    // Загружаем данные из файла, по умолчанию пустой массив.
    const parsed = loadJSON(ACTIVE_FILE, []);
    // Проходим по каждому загруженному заказу.
    parsed.forEach(o => {
      // Находим столик, связанный с заказом.
      const table = this.tables.find(t => t.id === o.tableId);
      // Если столик найден и заказ не закрыт (т.е. он все еще активен).
      if (table && o.status !== OrderStatus.CLOSED) {
        // Создаем новый экземпляр Order.
        const order = new Order(o.id, o.tableId, o.waiterId);
        // Восстанавливаем свойства заказа.
        order.items = o.items;
        order.status = o.status;
        order.createdAt = o.createdAt;
        order.closedAt = o.closedAt;
        order.finalTotal = o.finalTotal;
        // Добавляем восстановленный заказ в Map активных заказов.
        this.orders.set(o.id, order);
        // Помечаем столик как занятый.
        table.status = TableStatus.OCCUPIED;
      }
    });
  }

  /**
   * Добавляет закрытый заказ в историю продаж.
   * @param {Order} order - Объект закрытого заказа.
   */
  appendToHistory(order) {
    // Преобразуем заказ в JSON-формат и добавляем его в файл истории.
    appendToJSON(HISTORY_FILE, order.toJSON());
  }

  /**
   * Загружает историю продаж из файла.
   * @returns {Array} - Массив объектов истории продаж.
   */
  loadHistory() {
    // Загружаем данные из файла истории продаж.
    return loadJSON(HISTORY_FILE, []);
  }

  /**
   * Сохраняет текущее состояние склада в файл.
   */
  saveInventory() {
    // Преобразуем инвентарь в JSON-формат и сохраняем его.
    saveJSON(INVENTORY_FILE, this.inventory.toJSON());
  }

  /**
   * Загружает состояние склада из файла.
   */
  loadInventory() {
    // Загружаем данные из файла склада.
    const parsed = loadJSON(INVENTORY_FILE, []);
    // Если данные есть, восстанавливаем инвентарь из них.
    if (parsed.length > 0) {
      this.inventory = Inventory.fromJSON(parsed);
    }
  }

  /**
   * Сохраняет текущий список персонала в файл.
   */
  saveStaff() {
    // Преобразуем Map персонала в массив простых объектов (JSON-формат).
    const data = Array.from(this.staff.values()).map(s => s.toJSON());
    // Сохраняем массив в файл.
    saveJSON(STAFF_FILE, data);
  }

  /**
   * Сохраняет текущее состояние бюджета в файл.
   */
  saveBudget() {
    // Преобразуем бюджет в JSON-формат и сохраняем его.
    saveJSON('./budget.json', this.budget.toJSON());
  }

  /**
   * Загружает состояние бюджета из файла.
   */
  loadBudget() {
    // Загружаем данные из файла бюджета.
    const parsed = loadJSON('./budget.json', {});
    // Если данные есть, восстанавливаем бюджет из них.
    if (Object.keys(parsed).length > 0) {
      this.budget = Budget.fromJSON(parsed);
    }
  }

  /**
   * Загружает список персонала из файла, включая миграцию старых ролей.
   */
  loadStaff() {
    // Загружаем данные персонала из файла.
    const parsed = loadJSON(STAFF_FILE, []);
    let needsSave = false; // Флаг для отслеживания необходимости сохранения после миграции.
    // Проходим по каждому сотруднику.
    parsed.forEach(s_data => {
        // Если роль сотрудника старая ('waiter'), обновляем ее на новую каноническую роль.
        if (s_data.role === 'waiter') {
            s_data.role = StaffRoles.WAITER; // Обновляем роль на 'официант'.
            needsSave = true; // Отмечаем, что данные были изменены и требуют сохранения.
        }
        // Создаем новый экземпляр Staff и добавляем его в Map персонала.
        this.staff.set(s_data.id, Staff.fromJSON(s_data));
    });

    // Если в процессе загрузки были изменения (миграция ролей), сохраняем обновленный файл.
    if (needsSave) {
        this.saveStaff();
    }
  }

  /**
   * Загружает данные о рецептах из файла.
   */
  loadRecipes() {
    // Загружаем данные о рецептах из файла
    const parsed = loadJSON('./recipes.json', []);
    if (parsed.length > 0) {
      parsed.forEach(recipeData => {
        const recipe = Recipe.fromJSON(recipeData);
        this.recipes.set(recipe.id, recipe);
      });
    }
  }

  /**
   * Сохраняет текущее состояние рецептов в файл.
   */
  saveRecipes() {
    // Преобразуем Map рецептов в массив простых объектов (JSON-формат).
    const data = Array.from(this.recipes.values()).map(r => r.toJSON());
    // Сохраняем массив в файл.
    saveJSON('./recipes.json', data);
  }

  /**
   * Возвращает список всех доступных официантов.
   * @returns {Array<Staff>} - Массив объектов Staff, представляющих официантов.
   */
  getAvailableWaiters() {
    // Фильтруем весь персонал, оставляя только тех, чья роль соответствует WAITER.
    return Array.from(this.staff.values()).filter(s => s.role === StaffRoles.WAITER);
  }

  /**
   * Увольняет сотрудника по его ID или части ID.
   * @param {string} staffId - Полный или частичный ID сотрудника.
   * @returns {Staff|null} - Уволенный сотрудник или null, если не найден.
   */
  fireStaff(staffId) {
    let foundId = null; // Переменная для хранения полного ID найденного сотрудника.
    // Проверяем, существует ли сотрудник с полным ID.
    if (this.staff.has(staffId)) {
        foundId = staffId;
    } else {
        // Если нет, ищем сотрудника по части ID (например, последним 6 символам).
        for (const id of this.staff.keys()) {
            if (id.endsWith(staffId)) {
                foundId = id;
                break; // Нашли первого подходящего, выходим.
            }
        }
    }

    // Если сотрудник найден.
    if (foundId) {
        const staffMember = this.staff.get(foundId); // Получаем объект сотрудника.
        this.staff.delete(foundId); // Удаляем сотрудника из Map.
        this.saveStaff(); // Сохраняем обновленный список персонала.
        return staffMember; // Возвращаем уволенного сотрудника.
    }
    
    return null; // Если сотрудник не найден, возвращаем null.
  }

  // Методы для работы с рецептами через сервис
  
  /**
   * Создает новый рецепт
   * @param {string} dishId - ID блюда
   * @param {string} dishName - Название блюда
   * @param {Array} ingredients - Список ингредиентов
   * @returns {Recipe} - Созданный рецепт
   */
  createRecipe(dishId, dishName, ingredients = []) {
    const recipe = this.recipeService.createRecipe(dishId, dishName, ingredients);
    this.saveRecipes(); // Сохраняем изменения
    return recipe;
  }

  /**
   * Получает рецепт по ID
   * @param {string} id - ID рецепта
   * @returns {Recipe|null} - Рецепт или null, если не найден
   */
  getRecipe(id) {
    return this.recipeService.getRecipe(id);
  }

  /**
   * Получает рецепт по ID блюда
   * @param {string} dishId - ID блюда
   * @returns {Recipe|null} - Рецепт или null, если не найден
   */
  getRecipeByDishId(dishId) {
    return this.recipeService.getRecipeByDishId(dishId);
  }

  /**
   * Обновляет рецепт
   * @param {string} id - ID рецепта
   * @param {Object} updates - Объект с полями для обновления
   * @returns {boolean} - true, если обновление прошло успешно
   */
  updateRecipe(id, updates) {
    const result = this.recipeService.updateRecipe(id, updates);
    if (result) {
      this.saveRecipes(); // Сохраняем изменения
    }
    return result;
  }

  /**
   * Удаляет рецепт
   * @param {string} id - ID рецепта
   * @returns {boolean} - true, если удаление прошло успешно
   */
  deleteRecipe(id) {
    const result = this.recipeService.deleteRecipe(id);
    if (result) {
      this.saveRecipes(); // Сохраняем изменения
    }
    return result;
  }

  /**
   * Добавляет ингредиент в рецепт
   * @param {string} recipeId - ID рецепта
   * @param {string} ingredientId - ID ингредиента
   * @param {number} quantity - Количество ингредиента
   * @returns {boolean} - true, если добавление прошло успешно
   */
  addIngredientToRecipe(recipeId, ingredientId, quantity) {
    const result = this.recipeService.addIngredientToRecipe(recipeId, ingredientId, quantity);
    if (result) {
      this.saveRecipes(); // Сохраняем изменения
    }
    return result;
  }

  /**
   * Удаляет ингредиент из рецепта
   * @param {string} recipeId - ID рецепта
   * @param {string} ingredientId - ID ингредиента
   * @returns {boolean} - true, если удаление прошло успешно
   */
  removeIngredientFromRecipe(recipeId, ingredientId) {
    const result = this.recipeService.removeIngredientFromRecipe(recipeId, ingredientId);
    if (result) {
      this.saveRecipes(); // Сохраняем изменения
    }
    return result;
  }

  /**
   * Обновляет количество ингредиента в рецепте
   * @param {string} recipeId - ID рецепта
   * @param {string} ingredientId - ID ингредиента
   * @param {number} quantity - Новое количество
   * @returns {boolean} - true, если обновление прошло успешно
   */
  updateIngredientQuantityInRecipe(recipeId, ingredientId, quantity) {
    const result = this.recipeService.updateIngredientQuantityInRecipe(recipeId, ingredientId, quantity);
    if (result) {
      this.saveRecipes(); // Сохраняем изменения
    }
    return result;
  }

  /**
   * Проверяет, существует ли рецепт для указанного блюда
   * @param {string} dishId - ID блюда
   * @returns {boolean} - true, если рецепт существует
   */
  hasRecipeForDish(dishId) {
    return this.recipeService.hasRecipeForDish(dishId);
  }

  /**
   * Получает список ингредиентов для рецепта
   * @param {string} recipeId - ID рецепта
   * @returns {Array|null} - Массив ингредиентов или null, если рецепт не найден
   */
  getRecipeIngredients(recipeId) {
    return this.recipeService.getRecipeIngredients(recipeId);
  }

  /**
   * Добавляет расход в бюджет
   * @param {string} description - Описание расхода
  * @param {number} amount - Сумма расхода
  * @param {string} category - Категория расхода
  * @returns {Object} - Добавленная запись о расходе
  */
 addExpense(description, amount, category = 'Расход') {
   const expense = this.budget.addExpense(description, amount, category);
   this.saveBudget();
   return expense;
 }

 /**
  * Добавляет доход в бюджет
  * @param {string} description - Описание дохода
  * @param {number} amount - Сумма дохода
  * @param {string} category - Категория дохода
  * @returns {Object} - Добавленная запись о доходе
  */
 addIncome(description, amount, category = 'Доход') {
   const income = this.budget.addIncome(description, amount, category);
   this.saveBudget();
   return income;
 }

 /**
  * Получает текущий баланс бюджета
  * @returns {number} - Текущий баланс
  */
 getBudgetBalance() {
   return this.budget.getBalance();
 }

 /**
  * Получает все записи бюджета
  * @returns {Array} - Массив записей бюджета
  */
 getBudgetRecords() {
   return this.budget.getAllRecords();
 }

 /**
  * Получает статистику по категориям бюджета
  * @returns {Object} - Статистика по категориям
  */
 getBudgetCategoryStats() {
   return this.budget.getCategoryStats();
 }
}

// Экспортируем класс `Restaurant`.
module.exports = Restaurant;
