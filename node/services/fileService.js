// Импортируем встроенный модуль 'fs' (File System) для работы с файловой системой.
const fs = require('fs');

/**
 * Загружает и парсит данные из JSON-файла.
 * @param {string} filePath - Путь к файлу.
 * @param {any} [defaultValue=[]] - Значение, которое вернется, если файл не найден или произошла ошибка.
 * @returns {any} - Распарсенные данные из файла или значение по умолчанию.
 */
function loadJSON(filePath, defaultValue = []) {
  // Проверяем, существует ли файл по указанному пути.
  if (!fs.existsSync(filePath)) {
    // Если файла нет, возвращаем значение по умолчанию (обычно пустой массив).
    return defaultValue;
  }
  try {
    // Читаем содержимое файла синхронно в кодировке utf-8.
    const data = fs.readFileSync(filePath, 'utf-8');
    // Парсим текстовые данные из файла в JavaScript-объект.
    return JSON.parse(data);
  } catch (e) {
    // Если произошла ошибка при чтении или парсинге...
    console.warn(`Ошибка чтения или парсинга ${filePath}:`, e);
    // ...возвращаем значение по умолчанию, чтобы приложение не "упало".
    return defaultValue;
  }
}

/**
 * Сохраняет данные в JSON-файл.
 * @param {string} filePath - Путь к файлу.
 * @param {any} data - Данные для сохранения.
 */
function saveJSON(filePath, data) {
  try {
    // Синхронно записываем данные в файл.
    // JSON.stringify с параметрами `null, 2` форматирует JSON с отступами в 2 пробела для читаемости.
    fs.writeFileSync(filePath, JSON.stringify(data, null, 2));
  } catch (e) {
    // Если произошла ошибка при записи, выводим ее в консоль.
    console.error(`Ошибка записи в ${filePath}:`, e);
  }
}

/**
 * Добавляет элемент в JSON-файл, который представляет собой массив.
 * @param {string} filePath - Путь к файлу.
 * @param {any} item - Элемент для добавления.
 */
function appendToJSON(filePath, item) {
    // Загружаем текущие данные из файла (предполагается, что это массив).
    const data = loadJSON(filePath, []);
    // Добавляем новый элемент в конец массива.
    data.push(item);
    // Сохраняем обновленный массив обратно в файл.
    saveJSON(filePath, data);
}

// Экспортируем функции, чтобы их можно было использовать в других частях приложения.
module.exports = { loadJSON, saveJSON, appendToJSON };
