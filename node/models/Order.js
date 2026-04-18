// Импортируем библиотеку 'chalk' для стилизации вывода в консоли.
const chalk = require('chalk');
// Импортируем объект `OrderStatus` из файла конфигурации.
const { OrderStatus } = require('../config');

// Объявляем класс `Order`, представляющий модель заказа.
class Order {
  /**
   * Конструктор для создания нового заказа.
   * @param {string} id - Уникальный идентификатор заказа.
   * @param {string} tableId - ID столика, к которому привязан заказ.
   * @param {string|null} [waiterId=null] - ID официанта, обслуживающего заказ.
   */
  constructor(id, tableId, waiterId = null) {
    // Присваиваем ID заказа.
    this.id = id;
    // Присваиваем ID столика.
    this.tableId = tableId;
    // Присваиваем ID официанта.
    this.waiterId = waiterId;
    // Инициализируем пустой массив для хранения позиций заказа.
    this.items = [];
    // Устанавливаем начальный статус заказа как 'создан'.
    this.status = OrderStatus.CREATED;
    // Записываем дату и время создания заказа в формате ISO.
    this.createdAt = new Date().toISOString();
    // Инициализируем свойство для даты закрытия как неопределенное.
    this.closedAt = undefined;
    // Инициализируем свойство для итоговой суммы как неопределенное.
    this.finalTotal = undefined;
  }

  /**
   * Добавляет позицию в заказ или увеличивает количество, если позиция уже существует.
   * @param {object} menuItem - Объект блюда из меню.
   * @param {number} [quantity=1] - Количество.
   */
  addItem(menuItem, quantity = 1) {
    // Ищем, есть ли уже такая позиция в заказе.
    const existing = this.items.find(i => i.menuItemId === menuItem.id);
    // Если позиция найдена...
    if (existing) {
      // ...увеличиваем ее количество.
      existing.quantity += quantity;
    } else {
      // Иначе, добавляем новую позицию в массив `items`.
      this.items.push({
        menuItemId: menuItem.id, // ID блюда из меню.
        name: menuItem.name,     // Название блюда.
        price: menuItem.price,   // Цена за единицу.
        quantity,                // Количество.
      });
    }
  }

  /**
   * Рассчитывает общую стоимость всех позиций в заказе.
   * @returns {number} - Общая стоимость заказа.
   */
  getTotalPrice() {
    // Используем `reduce` для суммирования стоимостей всех позиций (цена * количество).
    return this.items.reduce((sum, item) => sum + item.price * item.quantity, 0);
  }

  /**
   * Возвращает отформатированную строку с кратким перечнем позиций заказа.
   * @returns {string} - Строка с позициями заказа.
   */
  getItemsSummary() {
    // Если в заказе нет позиций, возвращаем серую строку '(пустой)'.
    if (this.items.length === 0) return chalk.gray('(пустой)');
    // Иначе, создаем массив строк вида "Название ×Количество" и объединяем их через запятую.
    return this.items.map(i => `${chalk.white(i.name)} ${chalk.yellow('×' + i.quantity)}`).join(', ');
  }

  /**
   * Закрывает заказ, устанавливая финальный статус и сумму.
   * @param {number} total - Итоговая сумма заказа.
   */
  close(total) {
    // Меняем статус заказа на 'закрыт'.
    this.status = OrderStatus.CLOSED;
    // Устанавливаем текущую дату и время как время закрытия заказа.
    this.closedAt = new Date().toISOString();
    // Записываем итоговую сумму.
    this.finalTotal = total;
  }

  /**
   * Преобразует экземпляр класса в простой объект для сохранения в JSON.
   * @returns {object} - Объект с данными заказа.
   */
  toJSON() {
    // Возвращаем объект со всеми необходимыми для сохранения свойствами.
    return {
      id: this.id,
      tableId: this.tableId,
      waiterId: this.waiterId,
      items: this.items,
      status: this.status,
      createdAt: this.createdAt,
      closedAt: this.closedAt,
      finalTotal: this.finalTotal,
    };
  }
}

// Экспортируем класс `Order` для использования в других файлах.
module.exports = Order;
