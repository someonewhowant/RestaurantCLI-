package com.restaurant.shell;

import com.restaurant.entity.*;
import com.restaurant.entity.BudgetEntity.CategoryStatsEntity;
import com.restaurant.service.BudgetService.TodayStats;
import com.restaurant.service.OrderService.RecipeReportItem;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public class OutputFormatter {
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

    public static String error(String message) {
        return ANSI_RED + "❌ " + message + ANSI_RESET;
    }

    public static String success(String message) {
        return ANSI_GREEN + "✓ " + message + ANSI_RESET;
    }

    public static String listTables(List<TableEntity> tables) {
        StringBuilder sb = new StringBuilder();
        sb.append(ANSI_BOLD).append("\nСтолики:").append(ANSI_RESET).append("\n");
        for (TableEntity t : tables) {
            String statusColor = t.getStatus() == TableStatusEntity.FREE ? ANSI_GREEN : ANSI_RED;
            sb.append(String.format("  %s%-4s%s | %d мест | %s%s%s\n",
                ANSI_BOLD, t.getId(), ANSI_RESET, t.getCapacity(), statusColor, t.getStatus(), ANSI_RESET));
        }
        return sb.toString();
    }

    public static String listFreeTables(List<TableEntity> tables) {
        long count = tables.stream().filter(t -> t.getStatus() == TableStatusEntity.FREE).count();
        if (count == 0) {
            return ANSI_RED + "\nВсе заняты" + ANSI_RESET;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(ANSI_GREEN).append("\nСвободные:").append(ANSI_RESET).append("\n");
        tables.stream()
                .filter(t -> t.getStatus() == TableStatusEntity.FREE)
                .forEach(t -> sb.append(String.format("  %s%s%s (%d мест)\n", ANSI_BOLD, t.getId(), ANSI_RESET, t.getCapacity())));
        return sb.toString();
    }

    public static String listMenu(List<MenuItemEntity> menu) {
        StringBuilder sb = new StringBuilder();
        sb.append(ANSI_BOLD).append("\nМеню:").append(ANSI_RESET).append("\n");
        for (MenuItemEntity m : menu) {
            sb.append(String.format("  %s%-3s%s | %s%-20s%s | %s%.2f грн%s\n",
                ANSI_WHITE, m.getId(), ANSI_RESET,
                ANSI_WHITE, m.getName(), ANSI_RESET,
                ANSI_YELLOW, m.getPrice(), ANSI_RESET));
        }
        return sb.toString();
    }

    public static String listRecipes(List<RecipeReportItem> report) {
        StringBuilder sb = new StringBuilder();
        sb.append(ANSI_BOLD).append("\nТехнологические карты:").append(ANSI_RESET).append("\n");
        if (report.isEmpty()) {
            sb.append(ANSI_WHITE).append("  Рецептов нет").append(ANSI_RESET);
            return sb.toString();
        }
        for (RecipeReportItem r : report) {
            sb.append(String.format("\n🍲 %s%s%s\n", ANSI_PURPLE + ANSI_BOLD, r.dishName.toUpperCase(), ANSI_RESET));
            for (RecipeReportItem.IngredientInfo i : r.ingredients) {
                sb.append(String.format("   - %-15s : %s%.3f %s%s\n", i.name, ANSI_CYAN, i.qty, i.unit, ANSI_RESET));
            }
        }
        return sb.toString();
    }

    public static String listOrders(List<OrderEntity> orders, List<StaffEntity> staffList) {
        if (orders.isEmpty()) {
            return ANSI_WHITE + "Нет активных заказов" + ANSI_RESET;
        }
        Map<String, StaffEntity> staffMap = Map.of();
        for (StaffEntity s : staffList) {
            staffMap.put(s.getId(), s);
        }

        StringBuilder sb = new StringBuilder();
        sb.append(ANSI_BOLD).append("\nАктивные заказы:").append(ANSI_RESET).append("\n");
        for (OrderEntity o : orders) {
            StaffEntity waiter = o.getWaiterId() != null ? staffMap.get(o.getWaiterId()) : null;
            String waiterName = waiter != null ? ANSI_PURPLE + "(" + waiter.getName() + ")" + ANSI_RESET : ANSI_WHITE + "(нет офиц.)" + ANSI_RESET;
            sb.append(String.format("  %s%s%s | %s%s%s | %s | %s | %s%s%s\n",
                ANSI_CYAN, o.getId().substring(Math.max(0, o.getId().length() - 8)), ANSI_RESET,
                ANSI_BOLD, o.getTableId(), ANSI_RESET,
                waiterName, getItemsSummary(o), ANSI_GREEN, o.getStatus(), ANSI_RESET));
        }
        return sb.toString();
    }

    public static String showCurrent(OrderEntity currentOrder, List<StaffEntity> staffList) {
        if (currentOrder == null) {
            return ANSI_YELLOW + "Нет выбранного заказа" + ANSI_RESET;
        }

        Map<String, StaffEntity> staffMap = Map.of();
        for (StaffEntity s : staffList) {
            staffMap.put(s.getId(), s);
        }

        StaffEntity waiter = currentOrder.getWaiterId() != null ? staffMap.get(currentOrder.getWaiterId()) : null;
        String waiterName = waiter != null ?
            ANSI_PURPLE + waiter.getName() + " (id: " + waiter.getId().substring(Math.max(0, waiter.getId().length() - 6)) + ")" + ANSI_RESET :
            ANSI_WHITE + "не назначен" + ANSI_RESET;

        StringBuilder sb = new StringBuilder();
        sb.append("\n").append(ANSI_BOLD).append("Заказ:").append(ANSI_RESET).append("   ")
          .append(ANSI_CYAN).append(currentOrder.getId().substring(Math.max(0, currentOrder.getId().length() - 8))).append(ANSI_RESET).append("\n");
        sb.append(ANSI_BOLD).append("Стол:").append(ANSI_RESET).append("    ").append(currentOrder.getTableId()).append("\n");
        sb.append(ANSI_BOLD).append("Официант:").append(ANSI_RESET).append(" ").append(waiterName).append("\n");
        sb.append(ANSI_BOLD).append("Статус:").append(ANSI_RESET).append("  ").append(currentOrder.getStatus()).append("\n");
        sb.append(ANSI_BOLD).append("Позиции:").append(ANSI_RESET).append(" ").append(getItemsSummary(currentOrder)).append("\n");
        sb.append(ANSI_BOLD).append("Сумма:").append(ANSI_RESET).append("   ")
          .append(ANSI_GREEN).append(ANSI_BOLD).append(String.format("%.2f", currentOrder.getTotalPrice())).append(" грн").append(ANSI_RESET).append("\n");
        return sb.toString();
    }

    public static String listStaff(Collection<StaffEntity> staffList, String title, boolean numbered) {
        StringBuilder sb = new StringBuilder();
        sb.append(ANSI_BOLD).append(title).append(ANSI_RESET).append("\n");
        if (staffList.isEmpty()) {
            sb.append(ANSI_WHITE).append("  Список пуст").append(ANSI_RESET);
            return sb.toString();
        }
        int index = 1;
        for (StaffEntity s : staffList) {
            String prefix = numbered ? ANSI_YELLOW + (index++) + ". " + ANSI_RESET : "  ";
            sb.append(String.format("%sID: %s%s%s | %-15s | %s%s%s\n",
                prefix, ANSI_YELLOW, s.getId().substring(Math.max(0, s.getId().length() - 6)), ANSI_RESET,
                s.getName(), ANSI_CYAN, s.getRole(), ANSI_RESET));
        }
        return sb.toString();
    }

    public static String showStats(TodayStats stats) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("\n%sСегодня%s (%s):\n", ANSI_BOLD, ANSI_RESET, stats.date));
        sb.append("  Закрыто заказов: ").append(ANSI_CYAN).append(stats.orders).append(ANSI_RESET).append("\n");
        sb.append("  Выручка: ").append(ANSI_GREEN).append(ANSI_BOLD).append(String.format("%.2f", stats.total)).append(" грн").append(ANSI_RESET).append("\n");
        if (!stats.topItems.isEmpty()) {
            sb.append(ANSI_BOLD).append("\nТоп блюд:").append(ANSI_RESET).append("\n");
            for (Map.Entry<String, Integer> entry : stats.topItems) {
                sb.append(String.format("  %-20s — %s%d шт%s\n", entry.getKey(), ANSI_YELLOW, entry.getValue(), ANSI_RESET));
            }
        } else {
            sb.append(ANSI_WHITE).append("  Закрытых заказов сегодня нет").append(ANSI_RESET);
        }
        return sb.toString();
    }

    public static String showStock(Collection<InventoryItemEntity> items) {
        StringBuilder sb = new StringBuilder();
        sb.append(ANSI_BOLD).append("\nСклад:").append(ANSI_RESET).append("\n");
        if (items.isEmpty()) {
            sb.append(ANSI_WHITE).append("  Пусто").append(ANSI_RESET);
            return sb.toString();
        }
        for (InventoryItemEntity i : items) {
            String qtyStr = String.format("%.3f", i.getQuantity());
            String colorQty = i.getQuantity() <= 5 ? ANSI_RED + qtyStr + ANSI_RESET : ANSI_GREEN + qtyStr + ANSI_RESET;
            sb.append(String.format("  %-18s %s(%s)%s | %s %s\n", i.getName(), ANSI_WHITE, i.getId(), ANSI_RESET, colorQty, i.getUnit()));
        }
        return sb.toString();
    }

    public static String showLowStock(List<InventoryItemEntity> lowStockItems) {
        StringBuilder sb = new StringBuilder();
        sb.append(ANSI_BOLD).append(ANSI_RED).append("\nЗаканчивается:").append(ANSI_RESET).append("\n");
        if (lowStockItems.isEmpty()) {
            sb.append(ANSI_GREEN).append("  Всё в норме").append(ANSI_RESET);
            return sb.toString();
        }
        for (InventoryItemEntity i : lowStockItems) {
            sb.append(String.format("  %-18s | %s%.3f%s %s\n", i.getName(), ANSI_RED, i.getQuantity(), ANSI_RESET, i.getUnit()));
        }
        return sb.toString();
    }

    public static String showBudget(double balance, List<BudgetEntity.BudgetRecordEntity> records, Map<String, CategoryStatsEntity> categoryStats) {
        StringBuilder sb = new StringBuilder();
        sb.append(ANSI_BOLD).append("\nБюджет:").append(ANSI_RESET).append("\n");
        sb.append("  Баланс: ").append(ANSI_GREEN).append(ANSI_BOLD).append(String.format("%.2f", balance)).append(" грн").append(ANSI_RESET).append("\n");
        if (records.isEmpty()) {
            sb.append("  Нет записей");
            return sb.toString();
        }
        sb.append("\nЗаписи:\n");
        records.stream().limit(10).forEach(record -> {
            String typeSymbol = record.getType().equals("income") ? "+" : "-";
            String color = record.getType().equals("income") ? ANSI_GREEN : ANSI_RED;
            String amount = color + typeSymbol + String.format("%.2f", record.getAmount()) + " грн" + ANSI_RESET;
            sb.append(String.format("  %s | %s | %s (%s)\n", record.getDate().split("T")[0], amount, record.getDescription(), record.getCategory()));
        });
        sb.append("\nСтатистика по категориям:\n");
        for (Map.Entry<String, CategoryStatsEntity> entry : categoryStats.entrySet()) {
            double net = entry.getValue().income - entry.getValue().expense;
            sb.append("  ").append(entry.getKey()).append(":\n");
            sb.append("    Доход: ").append(ANSI_GREEN).append(String.format("%.2f", entry.getValue().income)).append(" грн").append(ANSI_RESET).append("\n");
            sb.append("    Расход: ").append(ANSI_RED).append(String.format("%.2f", entry.getValue().expense)).append(" грн").append(ANSI_RESET).append("\n");
            sb.append("    Чистый: ").append((net >= 0 ? ANSI_GREEN : ANSI_RED)).append(String.format("%.2f", net)).append(" грн").append(ANSI_RESET).append("\n");
        }
        return sb.toString();
    }

    private static String getItemsSummary(OrderEntity o) {
        if (o.getItems().isEmpty()) return ANSI_WHITE + "(пустой)" + ANSI_RESET;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < o.getItems().size(); i++) {
            OrderEntity.OrderItemEntity item = o.getItems().get(i);
            sb.append(ANSI_WHITE).append(item.getName()).append(ANSI_RESET)
              .append(" ").append(ANSI_YELLOW).append("×").append(item.getQuantity()).append(ANSI_RESET);
            if (i < o.getItems().size() - 1) sb.append(", ");
        }
        return sb.toString();
    }
}
