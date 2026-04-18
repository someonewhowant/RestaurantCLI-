// Импортируем встроенный модуль 'readline' для работы с вводом/выводом в консоли.
const readline = require('readline');
// Импортируем библиотеку 'chalk' для стилизации вывода в консоли.
const chalk = require('chalk');
// Импортируем основной класс `Restaurant`, содержащий бизнес-логику.
const Restaurant = require('./Restaurant');
// Импортируем функцию для обработки команд пользователя из модуля CLI.
const { processCommand } = require('./cli/commands');
// Импортируем модуль пользовательского интерфейса (UI) для отображения информации.
const ui = require('./cli/ui');
// Импортируем функцию `saveJSON` и константу `HISTORY_FILE` из сервиса работы с файлами.
const { saveJSON, HISTORY_FILE } = require('./services/fileService');

// Создаем интерфейс для чтения строк из стандартного ввода и записи в стандартный вывод.
const rl = readline.createInterface({
  input: process.stdin,       // Входной поток (клавиатура).
  output: process.stdout,     // Выходной поток (консоль).
  prompt: chalk.blue('chef> '), // Приглашение для ввода команды.
});

// Создаем экземпляр нашего ресторана.
const restaurant = new Restaurant('Весёлый Шеф');
// Инициализируем объект состояния приложения, который будет передаваться между командами.
let appState = {
    restaurant,       // Ссылка на экземпляр ресторана.
    currentOrder: null, // Текущий активный заказ (по умолчанию нет).
};

// Отображаем приветственное сообщение.
ui.showWelcome();
// Отображаем справку по командам.
ui.showHelp();
// Выводим первое приглашение для ввода команды.
rl.prompt();

// Обработчик события 'line' - срабатывает при вводе команды пользователем.
rl.on('line', (line) => {
  // Обрабатываем команду, используя функцию из `cli/commands.js`.
  const result = processCommand(line, appState);
  
  // Обновляем текущий заказ в состоянии приложения на основе результата обработки команды.
  appState.currentOrder = result.currentOrder;

  // Обрабатываем действие, возвращенное функцией `processCommand`.
  switch (result.action) {
    // Если команда 'exit' или 'quit'.
    case 'exit':
      rl.close(); // Закрываем интерфейс readline, что вызывает событие 'close'.
      break;

    // Если команда 'clear-history' требует подтверждения.
    case 'confirm_clear_history':
      // Запрашиваем подтверждение у пользователя.
      rl.question(chalk.yellow('Очистить историю продаж? (y/n): '), (ans) => {
        // Если пользователь ответил 'y' (да).
        if (ans.trim().toLowerCase() === 'y') {
          saveJSON(HISTORY_FILE, []); // Очищаем файл истории продаж.
          console.log(chalk.green('История очищена')); // Выводим подтверждение.
        } else {
          console.log('Отменено'); // Если пользователь отказался.
        }
        rl.prompt(); // Выводим следующее приглашение.
      });
      break;
    
    // Если требуется интерактивный выбор официанта (после команды 'open').
    case 'prompt_waiter_selection': {
      // Извлекаем контекст (ID столика и список официантов) из результата.
      const { tableId, waiters } = result.context;
      // Запрашиваем у пользователя номер официанта.
      rl.question(chalk.blue('Введите номер официанта: '), (choice) => {
        // Преобразуем ввод пользователя в число и корректируем для 0-индексации.
        const index = parseInt(choice, 10) - 1;
        // Проверяем, является ли выбор валидным.
        if (index >= 0 && index < waiters.length) {
          const waiterId = waiters[index].id; // Получаем ID выбранного официанта.
          // Создаем заказ с выбранным официантом.
          const order = restaurant.createOrder(tableId, waiterId);
          if (order) {
            appState.currentOrder = order; // Устанавливаем его как текущий.
            console.log(chalk.green(`✓ Официант ${waiters[index].name} назначен.`));
            console.log(chalk.green(`✓ Открыт заказ ${chalk.bold(order.id.slice(-8))} на столе ${tableId}`));
          } else {
            console.log(chalk.red(`Не удалось открыть заказ на столе ${tableId}.`)); // Ошибка создания заказа.
          }
        } else {
          console.log(chalk.red('Неверный выбор. Попробуйте снова.')); // Ошибка неверного номера.
        }
        rl.prompt(); // Выводим следующее приглашение.
      });
      break;
    }

    // Действие по умолчанию - просто вывести следующее приглашение.
    case 'prompt':
    default:
      rl.prompt();
      break;
  }
})
// Обработчик события 'close' - срабатывает при закрытии интерфейса readline.
.on('close', () => {
  console.log(chalk.magenta('\\nДо свидания! Сохраняем данные...'));
  // Сохраняем текущее состояние всех данных.
  restaurant.saveActiveOrders(); // Активные заказы.
  restaurant.saveInventory();   // Склад.
  restaurant.saveStaff();       // Персонал.
  console.log('Сессия завершена.');
  process.exit(0); // Завершаем процесс Node.js.
});
