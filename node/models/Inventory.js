// Объявляем класс `Inventory`, который управляет складскими запасами ингредиентов.
class Inventory {
  /**
   * Конструктор для создания нового экземпляра склада.
   * @param {Array} [initialItems=[]] - Начальный список ингредиентов для добавления на склад.
   */
  constructor(initialItems = []) {
    // Используем Map для эффективного хранения ингредиентов по их ID.
    this.items = new Map();
    // Если предоставлены начальные элементы, добавляем их.
    initialItems.forEach(item => this.addOrUpdate(item));
  }

  /**
   * Приватный метод для округления чисел до трех знаков после запятой,
   * чтобы избежать проблем с точностью чисел с плавающей точкой в JavaScript.
   * @param {number} num - Число для округления.
   * @returns {number} - Округленное число.
   */
  _round(num) {
    return Math.round(num * 1000) / 1000;
  }

  /**
   * Добавляет новый ингредиент на склад или обновляет существующий.
   * @param {object} item - Объект ингредиента с полями id, name, unit, quantity.
   */
  addOrUpdate(item) {
    // Проверяем, существует ли уже такой ингредиент на складе.
    const existing = this.items.get(item.id);
    if (existing) {
      // Если существует, обновляем количество, округляя его.
      existing.quantity = this._round(existing.quantity + item.quantity);
      // Обновляем метку времени последнего изменения.
      existing.updatedAt = new Date();
    } else {
      // Если ингредиента нет, добавляем новый, округляя количество и устанавливая метки времени.
      this.items.set(item.id, {
        ...item, // Копируем все свойства из переданного объекта.
        quantity: this._round(item.quantity),
        createdAt: new Date(), // Устанавливаем дату создания.
        updatedAt: new Date()  // Устанавливаем дату последнего обновления.
      });
    }
  }

  /**
   * Пополняет запас ингредиента на складе.
   * @param {string} ingredientId - ID ингредиента.
   * @param {number} quantity - Количество для пополнения.
   * @returns {boolean} - true, если пополнение прошло успешно, false в противном случае.
   */
  restock(ingredientId, quantity) {
    // Количество для пополнения должно быть положительным.
    if (quantity <= 0) return false;
    // Ингредиент должен существовать на складе.
    const item = this.items.get(ingredientId);
    if (!item) return false;
    
    // Увеличиваем количество и обновляем метку времени.
    item.quantity = this._round(item.quantity + quantity);
    item.updatedAt = new Date();
    return true;
  }

  /**
   * Списывает определенное количество ингредиента со склада.
   * @param {string} ingredientId - ID ингредиента.
   * @param {number} quantity - Количество для списания.
   * @returns {boolean} - true, если списание прошло успешно, false в противном случае.
   */
  deduct(ingredientId, quantity) {
    // Количество для списания должно быть положительным.
    if (quantity <= 0) return false;
    // Ингредиент должен существовать и его должно быть достаточно.
    const item = this.items.get(ingredientId);
    if (!item || this._round(item.quantity) < this._round(quantity)) return false;
    
    // Уменьшаем количество и обновляем метку времени.
    item.quantity = this._round(item.quantity - quantity);
    item.updatedAt = new Date();
    return true;
  }

  /**
   * Проверяет, достаточно ли ингредиента на складе.
   * @param {string} ingredientId - ID ингредиента.
   * @param {number} required - Требуемое количество.
   * @returns {boolean} - true, если достаточно, false в противном случае.
   */
  hasEnough(ingredientId, required) {
    // Получаем ингредиент и проверяем, существует ли он и достаточно ли его.
    const item = this.items.get(ingredientId);
    return !!item && this._round(item.quantity) >= this._round(required);
  }

  /**
   * Возвращает текущее количество ингредиента на складе.
   * @param {string} ingredientId - ID ингредиента.
   * @returns {number} - Количество ингредиента, или 0, если не найден.
   */
  getQuantity(ingredientId) {
    const item = this.items.get(ingredientId);
    return item ? item.quantity : 0;
  }

  /**
   * Возвращает объект ингредиента по его ID.
   * @param {string} ingredientId - ID ингредиента.
   * @returns {object|undefined} - Объект ингредиента или undefined, если не найден.
   */
  getItem(ingredientId) {
    return this.items.get(ingredientId);
  }

  /**
   * Возвращает массив всех ингредиентов на складе.
   * @returns {Array} - Массив объектов ингредиентов.
   */
  getAllItems() {
    return Array.from(this.items.values());
  }

  /**
   * Возвращает список ингредиентов с низким уровнем запасов.
   * @param {number} [threshold=5] - Порог, ниже которого запас считается низким.
   * @returns {Array} - Массив объектов ингредиентов с низким запасом.
   */
  getLowStockItems(threshold = 5) {
    return this.getAllItems().filter(item => item.quantity <= threshold);
  }

  /**
   * Преобразует состояние склада в массив простых объектов для сохранения в JSON.
   * Даты преобразуются в ISO-строки.
   * @returns {Array} - Массив объектов, готовых для сериализации.
   */
  toJSON() {
    return this.getAllItems().map(item => ({
      id: item.id,
      name: item.name,
      unit: item.unit,
      quantity: item.quantity,
      createdAt: item.createdAt.toISOString(), // Преобразуем дату в строку ISO.
      updatedAt: item.updatedAt.toISOString(), // Преобразуем дату в строку ISO.
    }));
  }

  /**
   * Статический метод для создания экземпляра `Inventory` из массива данных, загруженных из JSON.
   * Даты преобразуются обратно в объекты Date.
   * @param {Array} data - Массив объектов ингредиентов.
   * @returns {Inventory} - Новый экземпляр `Inventory`.
   */
  static fromJSON(data) {
    // Преобразуем строки даты обратно в объекты Date.
    const items = data.map(d => ({
      id: d.id,
      name: d.name,
      unit: d.unit,
      quantity: d.quantity,
      createdAt: new Date(d.createdAt), // Создаем объект Date из строки.
      updatedAt: new Date(d.updatedAt), // Создаем объект Date из строки.
    }));
    // Создаем новый экземпляр Inventory с восстановленными элементами.
    return new Inventory(items);
  }
}

// Экспортируем класс `Inventory`.
module.exports = Inventory;
