// Импортируем библиотеку 'chalk' для стилизации вывода в консоли.
const chalk = require('chalk');
// Импортируем модуль пользовательского интерфейса.
const ui = require('./ui');
// Импортируем перечисления `TableStatus` и `StaffRoles` из файла конфигурации.
const { TableStatus, StaffRoles } = require('../config');

/**
 * Обрабатывает введенную пользователем команду.
 * @param {string} line - Строка команды, введенная пользователем.
 * @param {object} state - Текущее состояние приложения, содержащее `restaurant` и `currentOrder`.
 * @returns {object} - Объект с обновленным `currentOrder` и `action` для `index.js`.
 */
function processCommand(line, state) {
  // Деструктурируем состояние для удобного доступа.
  let { restaurant, currentOrder } = state;
  // Разбиваем введенную строку на аргументы.
  const args = line.trim().split(/\s+/);
  // Извлекаем саму команду (первый аргумент), приводим к нижнему регистру.
  const cmd = args.length ? args[0].toLowerCase() : '';

  // Используем оператор switch для обработки различных команд.
  switch (cmd) {
    // Команда 'help' - показать справку.
    case 'help': ui.showHelp(); break;
    // Команда 'tables' - показать все столики.
    case 'tables': ui.listTables(restaurant.tables); break;
    // Команда 'free' - показать свободные столики.
    case 'free': ui.listFreeTables(restaurant.tables); break;
    // Команда 'menu' - показать меню.
    case 'menu': ui.listMenu(restaurant.menu); break;
    // Команда 'recipes' - показать технологические карты (рецепты).
    case 'recipes': ui.listRecipes(restaurant.getRecipeReport()); break;
    // Команда 'orders' - показать активные заказы.
    case 'orders': ui.listOrders(restaurant.orders, restaurant.staff); break;
    // Команда 'current' - показать детали текущего заказа.
    case 'current': ui.showCurrent(currentOrder, restaurant.staff); break;
    // Команды 'stats' или 'день' - показать статистику продаж за сегодня.
    case 'stats':
    case 'день': ui.showStats(restaurant.getTodaySalesStats()); break;
    // Команда 'stock' - показать остатки на складе.
    case 'stock': ui.showStock(restaurant.inventory.getAllItems()); break;
    // Команда 'lowstock' - показать ингредиенты с низким запасом.
    case 'lowstock': ui.showLowStock(restaurant.inventory.getLowStockItems()); break;

    // Команда 'budget' - показать бюджет.
    case 'budget': ui.showBudget(restaurant.getBudgetBalance(), restaurant.getBudgetRecords(), restaurant.getBudgetCategoryStats()); break;

    // Команда 'staff' - показать весь персонал.
    case 'staff':
        ui.listStaff(Array.from(restaurant.staff.values()));
        break;

    // Команда 'waiters' - показать только официантов.
    case 'waiters':
        // Фильтруем персонал по роли 'официант'.
        const waiters = Array.from(restaurant.staff.values()).filter(s => s.role === StaffRoles.WAITER);
        ui.listStaff(waiters);
        break;
    
    // Команда 'hire' - нанять нового сотрудника.
    case 'hire': {
        // Проверяем количество аргументов.
        if (args.length < 3) {
            console.log(chalk.red('Пример: hire официант Иван'));
            break; // Выходим, если аргументов недостаточно.
        }
        // Извлекаем введенную роль и имя.
        const roleInput = args[1].toLowerCase();
        const name = args.slice(2).join(' ');

        // Определяем псевдонимы ролей для удобства ввода.
        const roleAliases = {
            'waiter': StaffRoles.WAITER,   // Английский псевдоним для официанта.
            'официант': StaffRoles.WAITER, // Русский псевдоним для официанта.
            'chef': StaffRoles.CHEF,       // Английский псевдоним для повара.
            'повар': StaffRoles.CHEF,      // Русский псевдоним для повара.
            'manager': StaffRoles.MANAGER, // Английский псевдоним для менеджера.
            'менеджер': StaffRoles.MANAGER,// Русский псевдоним для менеджера.
        };

        // Получаем каноническую роль из псевдонимов.
        const canonicalRole = roleAliases[roleInput];

        // Проверяем, является ли введенная роль допустимой.
        if (!canonicalRole) {
            // Если роль неверна, выводим сообщение об ошибке с доступными ролями.
            const availableRoles = [StaffRoles.WAITER, StaffRoles.CHEF, StaffRoles.MANAGER].join(', ');
            console.log(chalk.red(`Неверная роль. Доступные роли: ${availableRoles}`));
            break;
        }

        // Добавляем нового сотрудника.
        const newStaff = restaurant.addStaff(name, canonicalRole);
        console.log(chalk.green(`✓ Нанят новый сотрудник: ${name} (${canonicalRole}), ID: ${newStaff.id.slice(-6)}`));
        break;
    }

    // Команда 'fire' - уволить сотрудника.
    case 'fire': {
        // Проверяем количество аргументов.
        if (args.length < 2) {
            console.log(chalk.red('Пример: fire staff-123456 (или последние 6 цифр ID)'));
            break;
        }
        // Извлекаем ID сотрудника.
        const staffId = args[1];
        // Вызываем метод увольнения.
        const firedStaff = restaurant.fireStaff(staffId);
        if (firedStaff) {
            // Если сотрудник уволен, выводим подтверждение.
            console.log(chalk.green(`✓ Уволен сотрудник: ${firedStaff.name} (${firedStaff.role}), ID: ${firedStaff.id.slice(-6)}`));
        } else {
            // Если сотрудник не найден, выводим ошибку.
            console.log(chalk.red(`Сотрудник с ID '${staffId}' не найден.`));
        }
        break;
    }

    // Команда 'open' - открыть новый заказ.
    case 'open': {
      // Проверяем количество аргументов.
      if (args.length < 2) {
        console.log(chalk.red('Пример: open t1 [id_официанта]'));
        break;
      }
      // Извлекаем ID столика и, если есть, ID официанта.
      const tableId = args[1];
      const providedWaiterId = args[2] || null;

      // Получаем список доступных официантов.
      const waiters = restaurant.getAvailableWaiters();
      // Если нет ни одного официанта, невозможно открыть заказ.
      if (waiters.length === 0) {
          console.log(chalk.red('⛔ Невозможно открыть заказ: в системе нет ни одного официанта.'));
          break;
      }

      let waiterIdToAssign = null; // Переменная для ID официанта, который будет назначен.

      if (providedWaiterId) {
        // Если ID официанта был предоставлен вручную.
        // Форматируем ID, если он не начинается с 'staff-'.
        const f_id = providedWaiterId.startsWith('staff-') ? providedWaiterId : `staff-${providedWaiterId}`;
        // Проверяем, существует ли официант с таким ID и является ли он официантом.
        const waiter = restaurant.staff.get(f_id);
        if (!waiter || waiter.role !== StaffRoles.WAITER) {
            console.log(chalk.red(`Официант с ID ${providedWaiterId} не найден или не является официантом.`));
            break;
        }
        waiterIdToAssign = waiter.id; // Назначаем этого официанта.

      } else if (waiters.length === 1) {
        // Если есть только один доступный официант, назначаем его автоматически.
        waiterIdToAssign = waiters[0].id;
        console.log(chalk.blue(`➢ На заказ автоматически назначен единственный официант: ${waiters[0].name}`));

      } else {
        // Если официантов несколько, предлагаем интерактивный выбор.
        ui.listStaff(waiters, { title: chalk.yellow('Выберите официанта для заказа:'), numbered: true });
        // Возвращаем специальное действие для index.js, чтобы он запросил выбор у пользователя.
        return { currentOrder, action: 'prompt_waiter_selection', context: { tableId, waiters } };
      }
      
      // Создаем заказ с выбранным столиком и назначенным официантом.
      const order = restaurant.createOrder(tableId, waiterIdToAssign);
      if (order) {
        currentOrder = order; // Устанавливаем новый заказ как текущий.
        console.log(chalk.green(`✓ Открыт заказ ${chalk.bold(order.id.slice(-8))} на столе ${tableId}`));
      } else {
        // Обработка ошибок, если заказ не удалось создать.
        const table = restaurant.tables.find(t => t.id === tableId);
        if (!table) {
            console.log(chalk.red(`Столик ${tableId} не существует.`));
        } else if (table.status !== TableStatus.FREE) {
            console.log(chalk.red(`Столик ${tableId} уже занят.`));
        }
      }
      break;
    }

    // Команда 'add' - добавить блюдо в текущий заказ.
    case 'add': {
      // Проверяем наличие активного заказа.
      if (!currentOrder) return console.log(chalk.yellow('⚠ Сначала выберите заказ (open <стол>)'));
      // Проверяем количество аргументов.
      if (args.length < 2) return console.log(chalk.red('Пример: add 1 2'));
      // Добавляем блюдо.
      const success = restaurant.addItemToOrder(currentOrder.id, args[1], parseInt(args[2]) || 1);
      if (success) {
        console.log(`Добавлено → ${currentOrder.getItemsSummary()}`);
      }
      break;
    }

    // Команда 'total' - показать сумму текущего заказа.
    case 'total':
      currentOrder
        ? console.log(`Сумма: ${chalk.green.bold(currentOrder.getTotalPrice() + ' грн')}`)
        : console.log(chalk.yellow('Нет активного заказа'));
      break;

    // Команда 'close' - закрыть текущий заказ.
    case 'close':
      // Проверяем наличие активного заказа.
      if (!currentOrder) return console.log(chalk.yellow('Нет активного заказа'));
      // Закрываем заказ.
      const total = restaurant.closeOrder(currentOrder.id);
      if (total > 0) {
        console.log(chalk.green(`✓ Заказ ${chalk.bold(currentOrder.id.slice(-8))} закрыт. Оплачено: ${chalk.bold(total + ' грн')}`));
        currentOrder = null; // Сбрасываем текущий заказ.
      }
      break;

    // Команда 'switch' - переключиться на другой заказ.
    case 'switch': {
      // Проверяем количество аргументов.
      if (args.length < 2) return console.log(chalk.red('Пример: switch 123'));
      const search = args[1]; // Часть ID для поиска.
      let found; // Переменная для найденного заказа.
      // Ищем заказ по части ID.
      for (const [id, o] of restaurant.orders) {
        if (id.includes(search)) { found = o; break; }
      }
      if (found) {
        currentOrder = found; // Устанавливаем найденный заказ как текущий.
        console.log(chalk.cyan(`🔀 Переключено на ${found.id.slice(-8)} (${found.tableId})`));
      } else {
        console.log(chalk.red(`Не найден`)); // Если заказ не найден.
      }
      break;
    }

    // Команда 'clear' - очистить все активные заказы.
    case 'clear':
      if (restaurant.orders.size === 0) {
        console.log(chalk.gray('Активных заказов нет'));
      } else {
        restaurant.orders.clear(); // Очищаем Map активных заказов.
        restaurant.tables.forEach(t => t.status = TableStatus.FREE); // Освобождаем все столики.
        restaurant.saveActiveOrders(); // Сохраняем пустое состояние.
        currentOrder = null; // Сбрасываем текущий заказ.
        console.log(chalk.green('Активные заказы очищены'));
      }
      break;

    // Команда 'clear-history' - запросить подтверждение на очистку истории.
    case 'clear-history':
      // Возвращаем специальное действие для index.js, чтобы запросить подтверждение.
      return { currentOrder, action: 'confirm_clear_history' };

    // Команда 'restock' - пополнить склад.
    case 'restock': {
      // Проверяем количество аргументов.
      if (args.length < 3) return console.log(chalk.red('Пример: restock beef 10'));
      const id = args[1]; // ID ингредиента.
      const qty = parseFloat(args[2]); // Количество для пополнения.
      // Проверяем валидность количества.
      if (isNaN(qty) || qty <= 0) return console.log(chalk.red('Количество должно быть > 0'));
      // Вызываем метод пополнения склада.
      if (restaurant.inventory.restock(id, qty)) {
        console.log(chalk.green(`✓ Пополнено ${id} на ${qty}`));
        restaurant.saveInventory(); // Сохраняем обновленный склад.
      } else {
        console.log(chalk.red(`Ингредиент ${id} не найден`)); // Если ингредиент не найден.
      }
      break;
    }

    // Команда 'expense' - добавить расход в бюджет.
    case 'expense': {
      // Проверяем количество аргументов.
      if (args.length < 3) return console.log(chalk.red('Пример: expense 100 "Покупка оборудования"'));
      const amount = parseFloat(args[1]); // Сумма расхода.
      const description = args.slice(2).join(' '); // Описание расхода.
      // Проверяем валидность суммы.
      if (isNaN(amount) || amount <= 0) return console.log(chalk.red('Сумма должна быть > 0'));
      // Добавляем расход в бюджет.
      restaurant.addExpense(description, amount);
      console.log(chalk.green(`✓ Добавлен расход: ${description} на ${amount} грн`));
      break;
    }

    // Команда 'income' - добавить доход в бюджет.
    case 'income': {
      // Проверяем количество аргументов.
      if (args.length < 3) return console.log(chalk.red('Пример: income 500 "Продажа"'));
      const amount = parseFloat(args[1]); // Сумма дохода.
      const description = args.slice(2).join(' '); // Описание дохода.
      // Проверяем валидность суммы.
      if (isNaN(amount) || amount <= 0) return console.log(chalk.red('Сумма должна быть > 0'));
      // Добавляем доход в бюджет.
      restaurant.addIncome(description, amount);
      console.log(chalk.green(`✓ Добавлен доход: ${description} на ${amount} грн`));
      break;
    }

    // Команды 'exit' или 'quit' - завершить работу приложения.
    case 'exit':
    case 'quit':
      // Возвращаем действие для index.js, чтобы он закрыл readline и завершил процесс.
      return { currentOrder, action: 'exit' };

    case '': break; // Игнорируем пустой ввод.

    // Команда не распознана.
    default:
      console.log(chalk.red('Неизвестная команда. Введите help'));
  }

  // По умолчанию возвращаем действие 'prompt' для продолжения запроса ввода.
  return { currentOrder, action: 'prompt' };
}

// Экспортируем функцию обработки команд.
module.exports = { processCommand };
