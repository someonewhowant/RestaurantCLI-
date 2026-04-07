package com.restaurant;

import com.restaurant.models.*;
import com.restaurant.cli.UI;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Restaurant restaurant = new Restaurant("Харчевня Три Таракана");
        Scanner scanner = new Scanner(System.in);
        Order currentOrder = null;

        UI.showWelcome();
        System.out.println("Введите 'help' для списка команд");

        while (true) {
            System.out.print(UI.ANSI_CYAN + "> " + UI.ANSI_RESET);
            String line = scanner.hasNextLine() ? scanner.nextLine() : "exit";
            if (line == null || line.trim().isEmpty()) continue;

            String[] parts = line.trim().split("\\s+");
            String cmd = parts[0].toLowerCase();

            try {
                switch (cmd) {
                    case "help":
                        UI.showHelp();
                        break;
                    case "tables":
                        UI.listTables(restaurant.getTables());
                        break;
                    case "free":
                        UI.listFreeTables(restaurant.getTables());
                        break;
                    case "menu":
                        UI.listMenu(restaurant.getMenu());
                        break;
                    case "recipes":
                        UI.listRecipes(restaurant.getRecipeReport());
                        break;
                    case "orders":
                        UI.listOrders(restaurant.getOrdersMap().values(), restaurant.getStaffMap());
                        break;
                    case "current":
                        UI.showCurrent(currentOrder, restaurant.getStaffMap());
                        break;
                    case "open":
                        if (parts.length < 2) {
                            System.out.println(UI.ANSI_RED + "Пример: open t1 [id_официанта]" + UI.ANSI_RESET);
                        } else {
                            String tableId = parts[1];
                            List<Staff> waiters = restaurant.getAvailableWaiters();
                            
                            if (waiters.isEmpty()) {
                                System.out.println(UI.ANSI_RED + "⛔ Невозможно открыть заказ: в системе нет ни одного официанта." + UI.ANSI_RESET);
                                break;
                            }

                            String waiterIdToAssign = null;

                            if (parts.length > 2) {
                                // ID provided manually
                                waiterIdToAssign = parts[2];
                            } else if (waiters.size() == 1) {
                                // Only one waiter, assign automatically
                                waiterIdToAssign = waiters.get(0).getId();
                                System.out.println(UI.ANSI_BLUE + "➢ На заказ автоматически назначен единственный официант: " + waiters.get(0).getName() + UI.ANSI_RESET);
                            } else {
                                // Multiple waiters, show selection list
                                UI.listStaff(waiters, UI.ANSI_YELLOW + "Выберите официанта для заказа:" + UI.ANSI_RESET, true);
                                System.out.print(UI.ANSI_YELLOW + "Введите номер: " + UI.ANSI_RESET);
                                String selection = scanner.nextLine();
                                try {
                                    int index = Integer.parseInt(selection.trim()) - 1;
                                    if (index >= 0 && index < waiters.size()) {
                                        waiterIdToAssign = waiters.get(index).getId();
                                    } else {
                                        System.out.println(UI.ANSI_RED + "Неверный номер" + UI.ANSI_RESET);
                                        break;
                                    }
                                } catch (Exception e) {
                                    System.out.println(UI.ANSI_RED + "Ошибка ввода" + UI.ANSI_RESET);
                                    break;
                                }
                            }

                            currentOrder = restaurant.createOrder(tableId, waiterIdToAssign);
                            if (currentOrder != null) {
                                System.out.println(UI.ANSI_GREEN + "✓ Открыт заказ " + currentOrder.getId().substring(Math.max(0, currentOrder.getId().length() - 8)) + " на столе " + tableId + UI.ANSI_RESET);
                            } else {
                                System.out.println(UI.ANSI_RED + "❌ Не удалось открыть заказ (стол занят или не существует)" + UI.ANSI_RESET);
                            }
                        }
                        break;
                    case "add":
                        if (currentOrder == null) {
                            System.out.println(UI.ANSI_YELLOW + "⚠ Сначала выберите заказ (open <стол>)" + UI.ANSI_RESET);
                        } else if (parts.length < 2) {
                            System.out.println(UI.ANSI_RED + "Пример: add 1 2" + UI.ANSI_RESET);
                        } else {
                            int qty = parts.length > 2 ? Integer.parseInt(parts[2]) : 1;
                            if (restaurant.addItemToOrder(currentOrder.getId(), parts[1], qty)) {
                                System.out.println(UI.ANSI_GREEN + "✓ Добавлено" + UI.ANSI_RESET);
                            } else {
                                System.out.println(UI.ANSI_RED + "❌ Не удалось добавить блюдо" + UI.ANSI_RESET);
                            }
                        }
                        break;
                    case "total":
                        if (currentOrder != null) {
                            System.out.println("Сумма: " + UI.ANSI_GREEN + String.format("%.2f грн", currentOrder.getTotalPrice()) + UI.ANSI_RESET);
                        } else {
                            System.out.println(UI.ANSI_YELLOW + "Нет активного заказа" + UI.ANSI_RESET);
                        }
                        break;
                    case "close":
                        if (currentOrder == null) {
                            System.out.println(UI.ANSI_YELLOW + "Нет активного заказа" + UI.ANSI_RESET);
                        } else {
                            double total = restaurant.closeOrder(currentOrder.getId());
                            if (total > 0) {
                                System.out.println(UI.ANSI_GREEN + "✓ Заказ закрыт. Оплачено: " + total + " грн" + UI.ANSI_RESET);
                                currentOrder = null;
                            } else {
                                System.out.println(UI.ANSI_RED + "❌ Не удалось закрыть заказ (недостаточно ингредиентов)" + UI.ANSI_RESET);
                            }
                        }
                        break;
                    case "switch":
                        if (parts.length < 2) {
                            System.out.println(UI.ANSI_RED + "Пример: switch <часть_id>" + UI.ANSI_RESET);
                        } else {
                            String search = parts[1];
                            Order found = null;
                            for (Order o : restaurant.getOrdersMap().values()) {
                                if (o.getId().contains(search)) { found = o; break; }
                            }
                            if (found != null) {
                                currentOrder = found;
                                System.out.println(UI.ANSI_CYAN + "🔀 Переключено на " + found.getId().substring(Math.max(0, found.getId().length() - 8)) + UI.ANSI_RESET);
                            } else {
                                System.out.println(UI.ANSI_RED + "Заказ не найден" + UI.ANSI_RESET);
                            }
                        }
                        break;
                    case "stats":
                    case "день":
                        UI.showStats(restaurant.getTodaySalesStats());
                        break;
                    case "stock":
                        UI.showStock(restaurant.getInventory().getAllItems());
                        break;
                    case "lowstock":
                        UI.showLowStock(restaurant.getInventory().getLowStockItems());
                        break;
                    case "restock":
                        if (parts.length < 3) {
                            System.out.println(UI.ANSI_RED + "Пример: restock beef 10" + UI.ANSI_RESET);
                        } else {
                            double qty = Double.parseDouble(parts[2]);
                            if (restaurant.getInventory().restock(parts[1], qty)) {
                                System.out.println(UI.ANSI_GREEN + "✓ Пополнено " + parts[1] + UI.ANSI_RESET);
                            } else {
                                System.out.println(UI.ANSI_RED + "Ингредиент не найден" + UI.ANSI_RESET);
                            }
                        }
                        break;
                    case "budget":
                        UI.showBudget(restaurant.getBudget().getBalance(), restaurant.getBudget().getAllRecords(), restaurant.getBudget().getCategoryStats());
                        break;
                    case "expense":
                        if (parts.length < 3) {
                            System.out.println(UI.ANSI_RED + "Пример: expense 100 Описание" + UI.ANSI_RESET);
                        } else {
                            double amount = Double.parseDouble(parts[1]);
                            String desc = String.join(" ", Arrays.copyOfRange(parts, 2, parts.length));
                            restaurant.addExpense(desc, amount);
                            System.out.println(UI.ANSI_GREEN + "✓ Расход добавлен" + UI.ANSI_RESET);
                        }
                        break;
                    case "income":
                        if (parts.length < 3) {
                            System.out.println(UI.ANSI_RED + "Пример: income 500 Описание" + UI.ANSI_RESET);
                        } else {
                            double amount = Double.parseDouble(parts[1]);
                            String desc = String.join(" ", Arrays.copyOfRange(parts, 2, parts.length));
                            restaurant.addIncome(desc, amount);
                            System.out.println(UI.ANSI_GREEN + "✓ Доход добавлен" + UI.ANSI_RESET);
                        }
                        break;
                    case "staff":
                        UI.listStaff(restaurant.getStaffMap().values(), "\nПерсонал:", false);
                        break;
                    case "waiters":
                        UI.listStaff(restaurant.getAvailableWaiters(), "\nОфицианты:", false);
                        break;
                    case "hire":
                        if (parts.length < 3) {
                            System.out.println(UI.ANSI_RED + "Пример: hire официант Иван" + UI.ANSI_RESET);
                        } else {
                            String roleInput = parts[1].toLowerCase();
                            String name = String.join(" ", Arrays.copyOfRange(parts, 2, parts.length));
                            
                            String canonicalRole = null;
                            if (roleInput.equals("официант") || roleInput.equals("waiter")) {
                                canonicalRole = StaffRoles.WAITER.getValue();
                            } else if (roleInput.equals("повар") || roleInput.equals("chef")) {
                                canonicalRole = StaffRoles.CHEF.getValue();
                            } else if (roleInput.equals("менеджер") || roleInput.equals("manager")) {
                                canonicalRole = StaffRoles.MANAGER.getValue();
                            }

                            if (canonicalRole == null) {
                                System.out.println(UI.ANSI_RED + "Неверная роль. Доступные: официант, повар, менеджер" + UI.ANSI_RESET);
                            } else {
                                Staff s = restaurant.addStaff(name, canonicalRole);
                                System.out.println(UI.ANSI_GREEN + "✓ Нанят: " + s.getName() + " (" + s.getRole() + "), ID: " + s.getId().substring(Math.max(0, s.getId().length()-6)) + UI.ANSI_RESET);
                            }
                        }
                        break;
                    case "fire":
                        if (parts.length < 2) {
                            System.out.println(UI.ANSI_RED + "Пример: fire <id>" + UI.ANSI_RESET);
                        } else {
                            Staff fired = restaurant.fireStaff(parts[1]);
                            if (fired != null) {
                                System.out.println(UI.ANSI_GREEN + "✓ Уволен: " + fired.getName() + UI.ANSI_RESET);
                            } else {
                                System.out.println(UI.ANSI_RED + "Сотрудник не найден" + UI.ANSI_RESET);
                            }
                        }
                        break;
                    case "clear":
                        restaurant.getOrdersMap().clear();
                        restaurant.getTables().forEach(t -> t.setStatus(TableStatus.FREE));
                        currentOrder = null;
                        System.out.println(UI.ANSI_GREEN + "Активные заказы очищены" + UI.ANSI_RESET);
                        break;
                    case "exit":
                    case "quit":
                        System.out.println("До свидания!");
                        return;
                    default:
                        System.out.println(UI.ANSI_RED + "Неизвестная команда. Введите 'help'" + UI.ANSI_RESET);
                }
            } catch (Exception e) {
                System.out.println(UI.ANSI_RED + "Ошибка: " + e.getMessage() + UI.ANSI_RESET);
            }
        }
    }
}
