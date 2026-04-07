package com.restaurant.cli;
import com.restaurant.models.*;
import com.restaurant.models.Budget.CategoryStats;
import java.util.Collection;
import java.util.List;
import java.util.Map;
public class UI {
    public static final String ANSI_RESET = "\u001B[0m";
    public static final String ANSI_BLACK = "\u001B[30m";
    public static final String ANSI_RED = "\u001B[31m";
    public static final String ANSI_GREEN = "\u001B[32m";
    public static final String ANSI_YELLOW = "\u001B[33m";
    public static final String ANSI_BLUE = "\u001B[34m";
    public static final String ANSI_PURPLE = "\u001B[35m";
    public static final String ANSI_CYAN = "\u001B[36m";
    public static final String ANSI_WHITE = "\u001B[37m";
    public static final String ANSI_BOLD = "\u001B[1m";
    public static void showWelcome() {
        System.out.println(ANSI_BLUE + "╔════════════════════════════════════════════╗" + ANSI_RESET);
        System.out.println(ANSI_BLUE + "║   " + ANSI_PURPLE + ANSI_BOLD + "ХАРЧЕВНЯ ТРИ ТАРАКАНА (JAVA)" + ANSI_RESET);
        System.out.println(ANSI_BLUE + "╚════════════════════════════════════════════╝\n" + ANSI_RESET);
    }
    public static void showHelp() {
        String cmdColor = ANSI_CYAN;
        String descColor = ANSI_WHITE;
        String headerColor = ANSI_YELLOW + ANSI_BOLD;
        System.out.println("\n" + headerColor + "Команды:" + ANSI_RESET);
        printCmd("help", "эта справка", cmdColor, descColor);
        printCmd("tables", "все столики", cmdColor, descColor);
        printCmd("free", "свободные столики", cmdColor, descColor);
        printCmd("menu", "меню", cmdColor, descColor);
        printCmd("recipes", "показать тех. карты (рецепты)", cmdColor, descColor);
        System.out.println("\n" + headerColor + "Заказы:" + ANSI_RESET);
        printCmd("orders", "активные заказы", cmdColor, descColor);
        printCmd("current", "текущий заказ", cmdColor, descColor);
        printCmd("open <стол> [id оф.]", "открыть заказ", cmdColor, descColor);
        printCmd("add <id> [кол]", "добавить блюдо", cmdColor, descColor);
        printCmd("total", "сумма текущего заказа", cmdColor, descColor);
        printCmd("close", "закрыть текущий заказ", cmdColor, descColor);
        printCmd("switch <часть id>", "переключиться на заказ", cmdColor, descColor);
        System.out.println("\n" + headerColor + "Склад и Статистика:" + ANSI_RESET);
        printCmd("stats / день", "статистика продаж за сегодня", cmdColor, descColor);
        printCmd("stock", "остатки на складе", cmdColor, descColor);
        printCmd("lowstock", "заканчивающиеся продукты", cmdColor, descColor);
        printCmd("restock <id> <n>", "пополнить склад", cmdColor, descColor);
        System.out.println("\n" + headerColor + "Бюджет:" + ANSI_RESET);
        printCmd("budget", "показать бюджет", cmdColor, descColor);
        printCmd("expense <сумма> <описание>", "добавить расход", cmdColor, descColor);
        printCmd("income <сумма> <описание>", "добавить доход", cmdColor, descColor);
        System.out.println("\n" + headerColor + "Персонал:" + ANSI_RESET);
        printCmd("staff", "весь персонал", cmdColor, descColor);
        printCmd("waiters", "только официанты", cmdColor, descColor);
        printCmd("hire <роль> <имя>", "нанять сотрудника", cmdColor, descColor);
        printCmd("fire <id>", "уволить сотрудника", cmdColor, descColor);
        System.out.println("\n" + headerColor + "Админ:" + ANSI_RESET);
        printCmd("clear", "очистить активные заказы", cmdColor, descColor);
        printCmd("exit / quit", "", ANSI_RED, "");
    }
    private static void printCmd(String cmd, String desc, String cmdColor, String descColor) {
        System.out.printf("  %s%-20s%s — %s%s%s\n", cmdColor, cmd, ANSI_RESET, descColor, desc, ANSI_RESET);
    }
    public static void listTables(List<Table> tables) {
        System.out.println(ANSI_BOLD + "\nСтолики:" + ANSI_RESET);
        for (Table t : tables) {
            String statusColor = t.getStatus() == TableStatus.FREE ? ANSI_GREEN : ANSI_RED;
            System.out.printf("  %s%-4s%s | %d мест | %s%s%s\n", ANSI_BOLD, t.getId(), ANSI_RESET, t.getCapacity(), statusColor, t.getStatus(), ANSI_RESET);
        }
    }
    public static void listFreeTables(List<Table> tables) {
        long count = tables.stream().filter(t -> t.getStatus() == TableStatus.FREE).count();
        System.out.println(count > 0 ? ANSI_GREEN + "\nСвободные:" + ANSI_RESET : ANSI_RED + "\nВсе заняты" + ANSI_RESET);
        tables.stream()
                .filter(t -> t.getStatus() == TableStatus.FREE)
                .forEach(t -> System.out.printf("  %s%s%s (%d мест)\n", ANSI_BOLD, t.getId(), ANSI_RESET, t.getCapacity()));
    }
    public static void listMenu(List<MenuItem> menu) {
        System.out.println(ANSI_BOLD + "\nМеню:" + ANSI_RESET);
        for (MenuItem m : menu) {
            System.out.printf("  %s%-3s%s | %s%-20s%s | %s%.2f грн%s\n", 
                ANSI_WHITE, m.getId(), ANSI_RESET, 
                ANSI_WHITE, m.getName(), ANSI_RESET, 
                ANSI_YELLOW, m.getPrice(), ANSI_RESET);
        }
    }
    public static void listRecipes(List<RecipeReportItem> report) {
        System.out.println(ANSI_BOLD + "\nТехнологические карты:" + ANSI_RESET);
        if (report.isEmpty()) {
            System.out.println(ANSI_WHITE + "  Рецептов нет" + ANSI_RESET);
            return;
        }
        for (RecipeReportItem r : report) {
            System.out.printf("\n🍲 %s%s%s\n", ANSI_PURPLE + ANSI_BOLD, r.dishName.toUpperCase(), ANSI_RESET);
            for (RecipeReportItem.IngredientInfo i : r.ingredients) {
                System.out.printf("   - %-15s : %s%.3f %s%s\n", i.name, ANSI_CYAN, i.qty, i.unit, ANSI_RESET);
            }
        }
    }
    public static void listOrders(Collection<Order> orders, Map<String, Staff> staff) {
        if (orders.isEmpty()) {
            System.out.println(ANSI_WHITE + "Нет активных заказов" + ANSI_RESET);
            return;
        }
        System.out.println(ANSI_BOLD + "\nАктивные заказы:" + ANSI_RESET);
        for (Order o : orders) {
            Staff waiter = o.getWaiterId() != null ? staff.get(o.getWaiterId()) : null;
            String waiterName = waiter != null ? ANSI_PURPLE + "(" + waiter.getName() + ")" + ANSI_RESET : ANSI_WHITE + "(нет офиц.)" + ANSI_RESET;
            System.out.printf("  %s%s%s | %s%s%s | %s | %s | %s%s%s\n", 
                ANSI_CYAN, o.getId().substring(Math.max(0, o.getId().length() - 8)), ANSI_RESET,
                ANSI_BOLD, o.getTableId(), ANSI_RESET,
                waiterName, getItemsSummary(o), ANSI_GREEN, o.getStatus(), ANSI_RESET);
        }
    }
    public static void showCurrent(Order currentOrder, Map<String, Staff> staff) {
        if (currentOrder == null) {
            System.out.println(ANSI_YELLOW + "Нет выбранного заказа" + ANSI_RESET);
            return;
        }
        Staff waiter = currentOrder.getWaiterId() != null ? staff.get(currentOrder.getWaiterId()) : null;
        String waiterName = waiter != null ? 
            ANSI_PURPLE + waiter.getName() + " (id: " + waiter.getId().substring(Math.max(0, waiter.getId().length() - 6)) + ")" + ANSI_RESET : 
            ANSI_WHITE + "не назначен" + ANSI_RESET;
        System.out.println("\n" + ANSI_BOLD + "Заказ:" + ANSI_RESET + "   " + ANSI_CYAN + currentOrder.getId().substring(Math.max(0, currentOrder.getId().length() - 8)) + ANSI_RESET);
        System.out.println(ANSI_BOLD + "Стол:" + ANSI_RESET + "    " + currentOrder.getTableId());
        System.out.println(ANSI_BOLD + "Официант:" + ANSI_RESET + " " + waiterName);
        System.out.println(ANSI_BOLD + "Статус:" + ANSI_RESET + "  " + currentOrder.getStatus());
        System.out.println(ANSI_BOLD + "Позиции:" + ANSI_RESET + " " + getItemsSummary(currentOrder));
        System.out.println(ANSI_BOLD + "Сумма:" + ANSI_RESET + "   " + ANSI_GREEN + ANSI_BOLD + String.format("%.2f", currentOrder.getTotalPrice()) + " грн" + ANSI_RESET);
    }
    public static void listStaff(Collection<Staff> staffList, String title, boolean numbered) {
        System.out.println(ANSI_BOLD + title + ANSI_RESET);
        if (staffList.isEmpty()) {
            System.out.println(ANSI_WHITE + "  Список пуст" + ANSI_RESET);
            return;
        }
        int index = 1;
        for (Staff s : staffList) {
            String prefix = numbered ? ANSI_YELLOW + (index++) + ". " + ANSI_RESET : "  ";
            System.out.printf("%sID: %s%s%s | %-15s | %s%s%s\n", 
                prefix, ANSI_YELLOW, s.getId().substring(Math.max(0, s.getId().length() - 6)), ANSI_RESET,
                s.getName(), ANSI_CYAN, s.getRole(), ANSI_RESET);
        }
    }
    public static void showStats(TodayStats stats) {
        System.out.printf("\n%sСегодня%s (%s):\n", ANSI_BOLD, ANSI_RESET, stats.date);
        System.out.println("  Закрыто заказов: " + ANSI_CYAN + stats.orders + ANSI_RESET);
        System.out.println("  Выручка: " + ANSI_GREEN + ANSI_BOLD + String.format("%.2f", stats.total) + " грн" + ANSI_RESET);
        if (!stats.topItems.isEmpty()) {
            System.out.println(ANSI_BOLD + "\nТоп блюд:" + ANSI_RESET);
            for (Map.Entry<String, Integer> entry : stats.topItems) {
                System.out.printf("  %-20s — %s%d шт%s\n", entry.getKey(), ANSI_YELLOW, entry.getValue(), ANSI_RESET);
            }
        } else {
            System.out.println(ANSI_WHITE + "  Закрытых заказов сегодня нет" + ANSI_RESET);
        }
    }
    public static void showStock(Collection<InventoryItem> items) {
        System.out.println(ANSI_BOLD + "\nСклад:" + ANSI_RESET);
        if (items.isEmpty()) {
            System.out.println(ANSI_WHITE + "  Пусто" + ANSI_RESET);
            return;
        }
        for (InventoryItem i : items) {
            String qtyStr = String.format("%.3f", i.getQuantity());
            String colorQty = i.getQuantity() <= 5 ? ANSI_RED + qtyStr + ANSI_RESET : ANSI_GREEN + qtyStr + ANSI_RESET;
            System.out.printf("  %-18s %s(%s)%s | %s %s\n", i.getName(), ANSI_WHITE, i.getId(), ANSI_RESET, colorQty, i.getUnit());
        }
    }
    public static void showLowStock(List<InventoryItem> lowStockItems) {
        System.out.println(ANSI_BOLD + ANSI_RED + "\nЗаканчивается:" + ANSI_RESET);
        if (lowStockItems.isEmpty()) {
            System.out.println(ANSI_GREEN + "  Всё в норме" + ANSI_RESET);
            return;
        }
        for (InventoryItem i : lowStockItems) {
            System.out.printf("  %-18s | %s%.3f%s %s\n", i.getName(), ANSI_RED, i.getQuantity(), ANSI_RESET, i.getUnit());
        }
    }
    public static void showBudget(double balance, List<Budget.BudgetRecord> records, Map<String, CategoryStats> categoryStats) {
        System.out.println(ANSI_BOLD + "\nБюджет:" + ANSI_RESET);
        System.out.println("  Баланс: " + ANSI_GREEN + ANSI_BOLD + String.format("%.2f", balance) + " грн" + ANSI_RESET);
        if (records.isEmpty()) {
            System.out.println("  Нет записей");
            return;
        }
        System.out.println("\nЗаписи:");
        records.stream().limit(10).forEach(record -> {
            String typeSymbol = record.getType().equals("income") ? "+" : "-";
            String color = record.getType().equals("income") ? ANSI_GREEN : ANSI_RED;
            String amount = color + typeSymbol + String.format("%.2f", record.getAmount()) + " грн" + ANSI_RESET;
            System.out.printf("  %s | %s | %s (%s)\n", record.getDate().split("T")[0], amount, record.getDescription(), record.getCategory());
        });
        System.out.println("\nСтатистика по категориям:");
        for (Map.Entry<String, CategoryStats> entry : categoryStats.entrySet()) {
            double net = entry.getValue().income - entry.getValue().expense;
            System.out.println("  " + entry.getKey() + ":");
            System.out.println("    Доход: " + ANSI_GREEN + String.format("%.2f", entry.getValue().income) + " грн" + ANSI_RESET);
            System.out.println("    Расход: " + ANSI_RED + String.format("%.2f", entry.getValue().expense) + " грн" + ANSI_RESET);
            System.out.println("    Чистый: " + (net >= 0 ? ANSI_GREEN : ANSI_RED) + String.format("%.2f", net) + " грн" + ANSI_RESET);
        }
    }
    private static String getItemsSummary(Order o) {
        if (o.getItems().isEmpty()) return ANSI_WHITE + "(пустой)" + ANSI_RESET;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < o.getItems().size(); i++) {
            Order.OrderItem item = o.getItems().get(i);
            sb.append(ANSI_WHITE).append(item.getName()).append(ANSI_RESET)
              .append(" ").append(ANSI_YELLOW).append("×").append(item.getQuantity()).append(ANSI_RESET);
            if (i < o.getItems().size() - 1) sb.append(", ");
        }
        return sb.toString();
    }
    public static class RecipeReportItem {
        public String dishName;
        public List<IngredientInfo> ingredients;
        public static class IngredientInfo {
            public String name, id, unit;
            public double qty;
        }
    }
    public static class TodayStats {
        public String date;
        public int orders;
        public double total;
        public List<Map.Entry<String, Integer>> topItems;
    }
}
