// Модель бюджета ресторана
class Budget {
  constructor() {
    // Инициализируем массив для хранения записей бюджета
    this.records = [];
    // Инициализируем начальный баланс
    this.balance = 0;
  }

  /**
   * Добавляет запись о доходе
   * @param {string} description - Описание дохода
   * @param {number} amount - Сумма дохода
   * @param {string} category - Категория дохода
   */
  addIncome(description, amount, category = 'Доход') {
    const record = {
      id: `inc-${Date.now()}`,
      type: 'income',
      description,
      amount: parseFloat(amount),
      category,
      date: new Date().toISOString(),
    };
    
    this.records.push(record);
    this.balance += parseFloat(amount);
    return record;
  }

  /**
   * Добавляет запись о расходе
   * @param {string} description - Описание расхода
   * @param {number} amount - Сумма расхода
   * @param {string} category - Категория расхода
   */
  addExpense(description, amount, category = 'Расход') {
    const record = {
      id: `exp-${Date.now()}`,
      type: 'expense',
      description,
      amount: parseFloat(amount),
      category,
      date: new Date().toISOString(),
    };
    
    this.records.push(record);
    this.balance -= parseFloat(amount);
    return record;
  }

  /**
   * Получает баланс
   * @returns {number} Текущий баланс
   */
  getBalance() {
    return this.balance;
  }

  /**
   * Получает все записи бюджета
   * @returns {Array} Массив записей бюджета
   */
  getAllRecords() {
    return [...this.records].sort((a, b) => new Date(b.date) - new Date(a.date));
  }

  /**
   * Получает записи по категории
   * @param {string} category - Категория
   * @returns {Array} Массив записей по категории
   */
  getRecordsByCategory(category) {
    return this.records.filter(record => record.category === category);
  }

  /**
   * Получает статистику по категориям
   * @returns {Object} Статистика по категориям
   */
  getCategoryStats() {
    const stats = {};
    this.records.forEach(record => {
      if (!stats[record.category]) {
        stats[record.category] = { income: 0, expense: 0 };
      }
      
      if (record.type === 'income') {
        stats[record.category].income += record.amount;
      } else {
        stats[record.category].expense += record.amount;
      }
    });
    
    return stats;
  }

  /**
   * Получает доходы за период
   * @param {string} startDate - Начальная дата (ISO)
   * @param {string} endDate - Конечная дата (ISO)
   * @returns {Array} Массив доходов за период
   */
  getIncomePeriod(startDate, endDate) {
    return this.records.filter(record => 
      record.type === 'income' &&
      record.date >= startDate &&
      record.date <= endDate
    );
  }

  /**
   * Получает расходы за период
   * @param {string} startDate - Начальная дата (ISO)
   * @param {string} endDate - Конечная дата (ISO)
   * @returns {Array} Массив расходов за период
   */
  getExpensesPeriod(startDate, endDate) {
    return this.records.filter(record => 
      record.type === 'expense' &&
      record.date >= startDate &&
      record.date <= endDate
    );
  }

  /**
   * Преобразует объект в JSON
   * @returns {Object} JSON представление объекта
   */
  toJSON() {
    return {
      records: this.records,
      balance: this.balance
    };
  }

  /**
   * Создает объект из JSON
   * @param {Object} data - Данные для восстановления
   * @returns {Budget} Новый объект Budget
   */
  static fromJSON(data) {
    const budget = new Budget();
    budget.records = data.records || [];
    budget.balance = data.balance || 0;
    return budget;
  }
}

module.exports = Budget;