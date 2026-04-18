// Импортируем объект `TableStatus` из файла конфигурации.
const { TableStatus } = require('../config');

// Объявляем класс `Table`, который представляет собой модель столика в ресторане.
class Table {
  /**
   * Конструктор для создания нового экземпляра столика.
   * @param {string} id - Уникальный идентификатор столика (например, 't1').
   * @param {number} capacity - Количество мест за столиком.
   * @param {string} [status=TableStatus.FREE] - Начальный статус столика, по умолчанию 'свободен'.
   */
  constructor(id, capacity, status = TableStatus.FREE) {
    // Присваиваем переданный ID свойству экземпляра.
    this.id = id;
    // Присваиваем переданную вместимость свойству экземпляра.
    this.capacity = capacity;
    // Присваиваем переданный статус свойству экземпляра.
    this.status = status;
  }
}

// Экспортируем класс `Table`, чтобы его можно было использовать в других файлах.
module.exports = Table;
