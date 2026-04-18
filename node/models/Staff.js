// Объявляем класс `Staff`, который представляет собой модель сотрудника.
class Staff {
  /**
   * Конструктор для создания нового сотрудника.
   * @param {string} id - Уникальный идентификатор.
   * @param {string} name - Имя сотрудника.
   * @param {string} role - Роль сотрудника (например, 'официант').
   * @param {string} [status='active'] - Статус сотрудника ('active' или 'inactive').
   */
  constructor(id, name, role, status = 'active') {
    // Присваиваем ID.
    this.id = id;
    // Присваиваем имя.
    this.name = name;
    // Присваиваем роль.
    this.role = role;
    // Присваиваем статус.
    this.status = status;
    // Записываем дату и время создания сотрудника в формате ISO.
    this.createdAt = new Date().toISOString();
  }

  /**
   * Преобразует экземпляр класса в простой объект для сохранения в JSON.
   * @returns {object} - Объект с данными сотрудника.
   */
  toJSON() {
    // Возвращаем объект, содержащий все ключевые свойства экземпляра.
    return {
      id: this.id,
      name: this.name,
      role: this.role,
      status: this.status,
      createdAt: this.createdAt,
    };
  }

  /**
   * Создает экземпляр класса `Staff` из простого объекта (например, после загрузки из JSON).
   * @param {object} data - Объект с данными сотрудника.
   * @returns {Staff} - Новый экземпляр класса `Staff`.
   */
  static fromJSON(data) {
    // Создаем новый экземпляр класса, передавая данные в конструктор.
    const staff = new Staff(data.id, data.name, data.role, data.status);
    // Восстанавливаем дату создания, так как конструктор генерирует новую.
    staff.createdAt = data.createdAt;
    // Возвращаем созданный экземпляр.
    return staff;
  }
}

// Экспортируем класс `Staff` для использования в других файлах.
module.exports = Staff;
