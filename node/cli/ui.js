// Импортируем библиотеку 'chalk' для стилизации вывода в консоли.
const chalk = require('chalk');
// Импортируем перечисления `TableStatus` и `StaffRoles` из файла конфигурации.
const { TableStatus, StaffRoles } = require('../config');

/**
 * Отображает приветственное сообщение при запуске CLI.
 */
function showWelcome() {
    // Выводим рамку и название ресторана, используя цвета chalk.
    console.log(chalk.blue('╔════════════════════════════════════════════╗'));
    console.log(chalk.blue('║   ') + chalk.magenta.bold('ХАРЧЕВНЯ ТРИ ТАРАКАНА'));
    console.log(chalk.blue('╚════════════════════════════════════════════╝\\n'));
}

/**
 * Отображает список доступных команд и их описание.
 */
function showHelp() {
  // Вспомогательная функция для форматирования названия команды.
  const cmd = (t) => chalk.cyan(t.padEnd(20));
  // Вспомогательная функция для форматирования описания команды.
  const desc = (t) => chalk.white(t);

  // Выводим общий заголовок для команд.
  console.log(`
${chalk.bold.yellow('Команды:')}

  ${cmd('help')} — ${desc('эта справка')}
  ${cmd('tables')} — ${desc('все столики')}
  ${cmd('free')} — ${desc('свободные столики')}
  ${cmd('menu')} — ${desc('меню')}
  ${cmd('recipes')} — ${desc('показать тех. карты (рецепты)')}
  
  ${chalk.bold.yellow('Заказы:')}
  ${cmd('orders')} — ${desc('активные заказы')}
  ${cmd('current')} — ${desc('текущий заказ')}
  ${cmd('open <стол> [id оф.]')} — ${desc('открыть заказ (open t1 staff-123)')}
  ${cmd('add <id> [кол]')} — ${desc('добавить блюдо (add 1 2)')}
  ${cmd('total')} — ${desc('сумма текущего заказа')}
  ${cmd('close')} — ${desc('закрыть текущий заказ')}
  ${cmd('switch <часть id>')} — ${desc('переключиться на заказ')}

  ${chalk.bold.yellow('Склад и Статистика:')}
  ${cmd('stats / день')} — ${desc('статистика продаж за сегодня')}
  ${cmd('stock')} — ${desc('остатки на складе')}
  ${cmd('lowstock')} — ${desc('заканчивающиеся продукты')}
  ${cmd('restock <id> <n>')} — ${desc('пополнить склад')}

  ${chalk.bold.yellow('Бюджет:')}
  ${cmd('budget')} — ${desc('показать бюджет')}
  ${cmd('expense <сумма> "описание"')} — ${desc('добавить расход')}
  ${cmd('income <сумма> "описание"')} — ${desc('добавить доход')}

  ${chalk.bold.yellow('Персонал:')}
  ${cmd('staff')} — ${desc('весь персонал')}
  ${cmd('waiters')} — ${desc('только официанты')}
  ${cmd('hire <роль> <имя>')} — ${desc('нанять (hire официант Иван)')}
  ${cmd('fire <id>')} — ${desc('уволить сотрудника (fire staff-123)')}

  ${chalk.bold.yellow('Админ:')}
  ${cmd('clear')} — ${desc('очистить активные заказы')}
  ${cmd('clear-history')} — ${desc('очистить историю продаж')}
  ${chalk.red('exit / quit')}
  `);
}

/**
 * Выводит список всех столиков с их статусами.
 * @param {Array<Table>} tables - Массив объектов столиков.
 */
function listTables(tables) {
  console.log(chalk.bold('\\nСтолики:'));
  tables.forEach(t => {
    // Определяем цвет статуса в зависимости от того, свободен столик или занят.
    const statusColor = t.status === TableStatus.FREE ? chalk.green : chalk.red;
    // Выводим информацию о столике.
    console.log(`  ${chalk.bold(t.id.padEnd(4))} | ${t.capacity} мест | ${statusColor(t.status)}`);
  });
}

/**
 * Выводит список только свободных столиков.
 * @param {Array<Table>} tables - Массив объектов столиков.
 */
function listFreeTables(tables) {
  // Фильтруем столики, оставляя только свободные.
  const free = tables.filter(t => t.status === TableStatus.FREE);
  // Выводим заголовок: "Свободные:" или "Все заняты".
  console.log(free.length ? chalk.green('\\nСвободные:') : chalk.red('\\nВсе заняты'));
  // Выводим информацию о каждом свободном столике.
  free.forEach(t => console.log(`  ${chalk.bold(t.id)} (${t.capacity} мест)`));
}

/**
 * Выводит список всех блюд в меню.
 * @param {Array<MenuItem>} menu - Массив объектов блюд меню.
 */
function listMenu(menu) {
  console.log(chalk.bold('\\nМеню:'));
  menu.forEach(m =>
    // Выводим информацию о блюде: ID, название, цена.
    console.log(`  ${chalk.gray(m.id.padEnd(3))} | ${chalk.white(m.name.padEnd(20))} | ${chalk.yellow(m.price + ' грн')}`)
  );
}

/**
 * Выводит отчет по рецептам блюд.
 * @param {Array<RecipeReportItem>} report - Массив объектов отчетов по рецептам.
 */
function listRecipes(report) {
  console.log(chalk.bold('\\nТехнологические карты:'));
  // Если отчетов нет, выводим сообщение.
  if (!report.length) {
    console.log(chalk.gray('  Рецептов нет'));
    return;
  }

  report.forEach(r => {
    // Выводим название блюда.
    console.log(`\\n🍲 ${chalk.magenta.bold(r.dishName.toUpperCase())}`);
    // Выводим список ингредиентов для данного блюда.
    r.ingredients.forEach(i => {
      console.log(`   - ${i.name.padEnd(15)} : ${chalk.cyan(i.qty + ' ' + i.unit)}`);
    });
  });
}

/**
 * Выводит список всех активных заказов.
 * @param {Map<string, Order>} orders - Map активных заказов.
 * @param {Map<string, Staff>} staff - Map всего персонала.
 */
function listOrders(orders, staff) {
  // Если нет активных заказов, выводим сообщение.
  if (orders.size === 0) return console.log(chalk.gray('Нет активных заказов'));
  console.log(chalk.bold('\\nАктивные заказы:'));
  orders.forEach((o, id) => {
    // Определяем имя официанта или "(нет офиц.)".
    const waiter = o.waiterId ? staff.get(o.waiterId) : null;
    const waiterName = waiter ? chalk.magenta(`(${waiter.name})`) : chalk.gray('(нет офиц.)');
    // Выводим информацию о заказе: ID, столик, официант, сводка позиций, статус.
    console.log(`  ${chalk.cyan(id.slice(-8))} | ${chalk.bold(o.tableId)} | ${waiterName} | ${o.getItemsSummary()} | ${chalk.green(o.status)}`)
  });
}

/**
 * Отображает подробную информацию о текущем выбранном заказе.
 * @param {Order|null} currentOrder - Текущий выбранный заказ.
 * @param {Map<string, Staff>} staff - Map всего персонала.
 */
function showCurrent(currentOrder, staff) {
  // Если нет текущего заказа, выводим сообщение.
  if (!currentOrder) return console.log(chalk.yellow('Нет выбранного заказа'));
  
  // Определяем имя официанта или "не назначен".
  const waiter = currentOrder.waiterId ? staff.get(currentOrder.waiterId) : null;
  const waiterName = waiter ? chalk.magenta(`${waiter.name} (id: ${waiter.id.slice(-6)})`) : chalk.gray('не назначен');

  // Выводим подробную информацию о заказе.
  console.log(`\\n${chalk.bold('Заказ:')}   ${chalk.cyan(currentOrder.id.slice(-8))}`);
  console.log(`${chalk.bold('Стол:')}    ${currentOrder.tableId}`);
  console.log(`${chalk.bold('Официант:')} ${waiterName}`);
  console.log(`${chalk.bold('Статус:')}  ${currentOrder.status}`);
  console.log(`${chalk.bold('Позиции:')} ${currentOrder.getItemsSummary() || chalk.gray('(пусто)')}`);
  console.log(`${chalk.bold('Сумма:')}   ${chalk.green.bold(currentOrder.getTotalPrice() + ' грн')}`);
}

/**
 * Выводит список персонала.
 * @param {Array<Staff>} staffList - Массив объектов Staff.
 * @param {object} [options] - Опции вывода.
 * @param {string} [options.title=chalk.bold('\nПерсонал:')] - Заголовок списка.
 * @param {boolean} [options.numbered=false] - Нужно ли нумеровать список.
 */
function listStaff(staffList, { title = chalk.bold('\\nПерсонал:'), numbered = false } = {}) {
    console.log(title); // Выводим заголовок.
    // Если список пуст, выводим сообщение.
    if (staffList.length === 0) {
        console.log(chalk.gray('  Список пуст'));
        return;
    }
    // Проходим по каждому сотруднику.
    staffList.forEach((s, index) => {
        // Определяем префикс (номер или просто отступ).
        const prefix = numbered ? `${chalk.yellow(index + 1)}. ` : '  ';
        // Выводим информацию о сотруднике.
        console.log(`${prefix}ID: ${chalk.yellow(s.id.slice(-6))} | ${s.name.padEnd(15)} | ${chalk.cyan(s.role)}`);
    });
}

/**
 * Выводит статистику продаж за сегодняшний день.
 * @param {object} stats - Объект статистики.
 */
function showStats(stats) {
  console.log(`\\n${chalk.bold('Сегодня')} (${stats.date}):`);
  console.log(`  Закрыто заказов: ${chalk.cyan(stats.orders)}`);
  console.log(`  Выручка: ${chalk.green.bold(stats.total + ' грн')}`);
  // Если есть топ-блюда, выводим их.
  if (stats.topItems.length) {
    console.log(chalk.bold('\\nТоп блюд:'));
    stats.topItems.forEach(([n, q]) => console.log(`  ${n.padEnd(20)} — ${chalk.yellow(q + ' шт')}`));
  } else {
    console.log(chalk.gray('  Закрытых заказов сегодня нет'));
  }
}

/**
 * Выводит текущие остатки на складе.
 * @param {Array<InventoryItem>} items - Массив объектов ингредиентов.
 */
function showStock(items) {
  console.log(chalk.bold('\\nСклад:'));
  // Если склад пуст, выводим сообщение.
  if (!items.length) return console.log(chalk.gray('  Пусто'));
  items.forEach(i => {
    const qtyStr = i.quantity.toFixed(3); // Форматируем количество.
    // Выбираем цвет в зависимости от уровня запаса.
    const colorQty = i.quantity <= 5 ? chalk.red(qtyStr) : chalk.green(qtyStr);
    // Выводим информацию об ингредиенте.
    console.log(`  ${i.name.padEnd(18)} ${chalk.gray('(' + i.id + ')')} | ${colorQty} ${i.unit}`);
  });
}

/**
 * Выводит список ингредиентов с низким уровнем запасов.
 * @param {Array<InventoryItem>} lowStockItems - Массив объектов ингредиентов с низким запасом.
 */
function showLowStock(lowStockItems) {
  console.log(chalk.bold.red('\\nЗаканчивается:'));
  // Если нет ингредиентов с низким запасом, выводим позитивное сообщение.
  if (!lowStockItems.length) return console.log(chalk.green('  Всё в норме'));
  lowStockItems.forEach(i =>
    // Выводим информацию об ингредиенте с низким запасом.
    console.log(`  ${i.name.padEnd(18)} | ${chalk.red(i.quantity.toFixed(3))} ${i.unit}`)
  );
}

/**
 * Выводит информацию о бюджете.
 * @param {number} balance - Текущий баланс
 * @param {Array} records - Массив записей бюджета
 * @param {Object} categoryStats - Статистика по категориям
 */
function showBudget(balance, records, categoryStats) {
  console.log(chalk.bold('\\nБюджет:'));
  console.log(`  Баланс: ${chalk.green.bold(balance + ' грн')}`);
  
  if (records.length === 0) {
    console.log('  Нет записей');
    return;
  }
  
  console.log('\\nЗаписи:');
  // Выводим последние 10 записей
  records.slice(0, 10).forEach(record => {
    const typeSymbol = record.type === 'income' ? '+' : '-';
    const amount = chalk[record.type === 'income' ? 'green' : 'red'](typeSymbol + record.amount + ' грн');
    console.log(`  ${record.date.split('T')[0]} | ${amount} | ${record.description} (${record.category})`);
  });
  
  console.log('\\nСтатистика по категориям:');
  for (const [category, stats] of Object.entries(categoryStats)) {
    const income = stats.income || 0;
    const expense = stats.expense || 0;
    const net = income - expense;
    console.log(`  ${category}:`);
    console.log(`    Доход: ${chalk.green(income + ' грн')}`);
    console.log(`    Расход: ${chalk.red(expense + ' грн')}`);
    console.log(`    Чистый: ${net >= 0 ? chalk.green(net + ' грн') : chalk.red(net + ' грн')}`);
  }
}

// Экспортируем все функции для использования в других частях CLI.
module.exports = {
  showWelcome,
  showHelp,
  listTables,
  listFreeTables,
  listMenu,
  listRecipes,
  listOrders,
  showCurrent,
  listStaff,
  showStats,
  showStock,
  showLowStock,
  showBudget
};

