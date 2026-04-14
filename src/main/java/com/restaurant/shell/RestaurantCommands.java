package com.restaurant.shell;

import com.restaurant.entity.*;
import com.restaurant.entity.RecipeEntity.IngredientRequirementEntity;
import com.restaurant.service.*;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;

import java.util.*;

@ShellComponent
public class RestaurantCommands {

    private final MenuService menuService;
    private final TableService tableService;
    private final InventoryService inventoryService;
    private final StaffService staffService;
    private final BudgetService budgetService;
    private final RecipeService recipeService;
    private final OrderService orderService;

    private OrderEntity currentOrder;

    public RestaurantCommands(MenuService menuService,
                              TableService tableService,
                              InventoryService inventoryService,
                              StaffService staffService,
                              BudgetService budgetService,
                              RecipeService recipeService,
                              OrderService orderService) {
        this.menuService = menuService;
        this.tableService = tableService;
        this.inventoryService = inventoryService;
        this.staffService = staffService;
        this.budgetService = budgetService;
        this.recipeService = recipeService;
        this.orderService = orderService;

        initDemoDataIfEmpty();
    }

    private void initDemoDataIfEmpty() {
        if (menuService.getAllMenuItems().isEmpty()) {
            menuService.addMenuItem(new MenuItemEntity("1", "Борщ", 120));
            menuService.addMenuItem(new MenuItemEntity("2", "Котлета по-киевски", 250));
            menuService.addMenuItem(new MenuItemEntity("3", "Компот", 50));
            menuService.addMenuItem(new MenuItemEntity("4", "Цезарь", 180));
            menuService.addMenuItem(new MenuItemEntity("5", "Паста карбонара", 220));

            tableService.addTable(new TableEntity("t1", 4));
            tableService.addTable(new TableEntity("t2", 2));
            tableService.addTable(new TableEntity("t3", 6));
            tableService.addTable(new TableEntity("t4", 4));

            if (inventoryService.getAllItems().isEmpty()) {
                inventoryService.addItem(new InventoryItemEntity("beef", "Говядина", "кг", 15));
                inventoryService.addItem(new InventoryItemEntity("potato", "Картофель", "кг", 40));
                inventoryService.addItem(new InventoryItemEntity("beet", "Свёкла", "кг", 8));
                inventoryService.addItem(new InventoryItemEntity("cabbage", "Капуста", "кг", 12));
                inventoryService.addItem(new InventoryItemEntity("flour", "Мука", "кг", 10));
            }

            recipeService.createRecipe("1", "Борщ", Arrays.asList(
                new IngredientRequirementEntity("beet", 0.3),
                new IngredientRequirementEntity("potato", 0.4),
                new IngredientRequirementEntity("cabbage", 0.2)
            ));

            recipeService.createRecipe("2", "Котлета по-киевски", Arrays.asList(
                new IngredientRequirementEntity("beef", 0.25),
                new IngredientRequirementEntity("flour", 0.05)
            ));

            recipeService.createRecipe("3", "Компот", Arrays.asList(
                new IngredientRequirementEntity("beet", 0.3),
                new IngredientRequirementEntity("potato", 0.4),
                new IngredientRequirementEntity("cabbage", 0.2)
            ));
        }
    }

    @ShellMethod(key = "tables", value = "Показать все столики")
    public String showTables() {
        return OutputFormatter.listTables(tableService.getAllTables());
    }

    @ShellMethod(key = "free", value = "Показать свободные столики")
    public String showFreeTables() {
        return OutputFormatter.listFreeTables(tableService.getAllTables());
    }

    @ShellMethod(key = "menu", value = "Показать меню")
    public String showMenu() {
        return OutputFormatter.listMenu(menuService.getAllMenuItems());
    }

    @ShellMethod(key = "recipes", value = "Показать технологические карты (рецепты)")
    public String showRecipes() {
        return OutputFormatter.listRecipes(orderService.getRecipeReport());
    }

    @ShellMethod(key = "orders", value = "Показать активные заказы")
    public String showOrders() {
        return OutputFormatter.listOrders(orderService.getAllOrders(), staffService.getAllStaff());
    }

    @ShellMethod(key = "current", value = "Показать текущий заказ")
    public String showCurrent() {
        return OutputFormatter.showCurrent(currentOrder, staffService.getAllStaff());
    }

    @ShellMethod(key = "open", value = "Открыть заказ на столе")
    public String openOrder(@ShellOption({"1"}) String tableId,
                           @ShellOption(value = {"2"}, defaultValue = ShellOption.NULL) String waiterId) {
        Optional<TableEntity> tableOpt = tableService.getTableById(tableId);
        if (tableOpt.isEmpty() || !tableService.isTableFree(tableId)) {
            return OutputFormatter.error("Стол занят или не существует");
        }

        List<StaffEntity> waiters = staffService.getAvailableWaiters();
        if (waiters.isEmpty()) {
            return OutputFormatter.error("Невозможно открыть заказ: в системе нет ни одного официанта");
        }

        String resolvedWaiterId = waiterId;
        if (waiterId == null) {
            if (waiters.size() == 1) {
                resolvedWaiterId = waiters.get(0).getId();
            } else {
                return OutputFormatter.error("Несколько официантов доступны. Укажите ID: open " + tableId + " <id_официанта>");
            }
        } else if (!staffService.staffExists(waiterId)) {
            Optional<StaffEntity> waiterOpt = waiters.stream()
                    .filter(s -> s.getId().endsWith(waiterId))
                    .findFirst();
            if (waiterOpt.isPresent()) {
                resolvedWaiterId = waiterOpt.get().getId();
            } else {
                return OutputFormatter.error("Официант не найден");
            }
        }

        tableService.updateTableStatus(tableId, TableStatusEntity.OCCUPIED);
        currentOrder = orderService.createOrder(tableId, resolvedWaiterId);

        String shortId = currentOrder.getId().substring(Math.max(0, currentOrder.getId().length() - 8));
        return OutputFormatter.success("Открыт заказ " + shortId + " на столе " + tableId);
    }

    @ShellMethod(key = "add", value = "Добавить блюдо в заказ")
    public String addToOrder(@ShellOption({"1"}) String menuItemId,
                            @ShellOption(value = {"2"}, defaultValue = "1") int quantity) {
        if (currentOrder == null) {
            return OutputFormatter.error("Сначала откройте заказ (open <стол>)");
        }
        if (orderService.addItemToOrder(currentOrder.getId(), menuItemId, quantity)) {
            return OutputFormatter.success("Блюдо добавлено");
        }
        return OutputFormatter.error("Не удалось добавить блюдо");
    }

    @ShellMethod(key = "total", value = "Показать сумму текущего заказа")
    public String showTotal() {
        if (currentOrder == null) {
            return OutputFormatter.error("Нет активного заказа");
        }
        return "Сумма: " + OutputFormatter.ANSI_GREEN + String.format("%.2f грн", currentOrder.getTotalPrice()) + OutputFormatter.ANSI_RESET;
    }

    @ShellMethod(key = "close", value = "Закрыть текущий заказ")
    public String closeOrder() {
        if (currentOrder == null) {
            return OutputFormatter.error("Нет активного заказа");
        }

        String tableId = currentOrder.getTableId();
        double total = orderService.closeOrder(currentOrder.getId());

        if (total > 0) {
            tableService.updateTableStatus(tableId, TableStatusEntity.FREE);
            budgetService.addIncome("Заказ " + currentOrder.getId().substring(Math.max(0, currentOrder.getId().length() - 8)), total, "Продажи");
            currentOrder = null;
            return OutputFormatter.success("Заказ закрыт. Оплачено: " + total + " грн");
        }

        return OutputFormatter.error("Не удалось закрыть заказ (недостаточно ингредиентов)");
    }

    @ShellMethod(key = "switch", value = "Переключиться на другой заказ")
    public String switchOrder(@ShellOption({"1"}) String searchId) {
        OrderEntity found = null;
        for (OrderEntity o : orderService.getAllOrders()) {
            if (o.getId().contains(searchId)) {
                found = o;
                break;
            }
        }
        if (found != null) {
            currentOrder = found;
            String shortId = found.getId().substring(Math.max(0, found.getId().length() - 8));
            return OutputFormatter.success("Переключено на " + shortId);
        }
        return OutputFormatter.error("Заказ не найден");
    }

    @ShellMethod(key = {"stats", "день"}, value = "Статистика продаж за сегодня")
    public String showStats() {
        return OutputFormatter.showStats(budgetService.getTodaySalesStats());
    }

    @ShellMethod(key = "stock", value = "Показать остатки на складе")
    public String showStock() {
        return OutputFormatter.showStock(inventoryService.getAllItems());
    }

    @ShellMethod(key = "lowstock", value = "Показать заканчивающиеся продукты")
    public String showLowStock() {
        return OutputFormatter.showLowStock(inventoryService.getLowStockItems());
    }

    @ShellMethod(key = "restock", value = "Пополнить склад")
    public String restock(@ShellOption({"1"}) String itemId,
                         @ShellOption({"2"}) double quantity) {
        if (inventoryService.restock(itemId, quantity)) {
            return OutputFormatter.success("Пополнено: " + itemId);
        }
        return OutputFormatter.error("Ингредиент не найден");
    }

    @ShellMethod(key = "budget", value = "Показать бюджет")
    public String showBudget() {
        return OutputFormatter.showBudget(
            budgetService.getBalance(),
            budgetService.getAllRecords(),
            budgetService.getCategoryStats()
        );
    }

    @ShellMethod(key = "expense", value = "Добавить расход")
    public String addExpense(@ShellOption({"1"}) double amount,
                            @ShellOption({"2"}) String description) {
        budgetService.addExpense(description, amount, "Расход");
        return OutputFormatter.success("Расход добавлен: " + amount + " грн");
    }

    @ShellMethod(key = "income", value = "Добавить доход")
    public String addIncome(@ShellOption({"1"}) double amount,
                           @ShellOption({"2"}) String description) {
        budgetService.addIncome(description, amount, "Доход");
        return OutputFormatter.success("Доход добавлен: " + amount + " грн");
    }

    @ShellMethod(key = "staff", value = "Показать весь персонал")
    public String showStaff() {
        return OutputFormatter.listStaff(staffService.getAllStaff(), "\nПерсонал:", false);
    }

    @ShellMethod(key = "waiters", value = "Показать официантов")
    public String showWaiters() {
        return OutputFormatter.listStaff(staffService.getAvailableWaiters(), "\nОфицианты:", false);
    }

    @ShellMethod(key = "hire", value = "Нанять сотрудника")
    public String hireStaff(@ShellOption({"1"}) String role,
                           @ShellOption({"2"}) String name) {
        String canonicalRole = normalizeRole(role);
        if (canonicalRole == null) {
            return OutputFormatter.error("Неверная роль. Доступные: официант, повар, менеджер");
        }
        StaffEntity staff = staffService.addStaff(name, canonicalRole);
        String shortId = staff.getId().substring(Math.max(0, staff.getId().length() - 6));
        return OutputFormatter.success("Нанят: " + staff.getName() + " (" + staff.getRole() + "), ID: " + shortId);
    }

    @ShellMethod(key = "fire", value = "Уволить сотрудника")
    public String fireStaff(@ShellOption({"1"}) String staffId) {
        StaffEntity fired = staffService.fireStaff(staffId);
        if (fired != null) {
            return OutputFormatter.success("Уволен: " + fired.getName());
        }
        return OutputFormatter.error("Сотрудник не найден");
    }

    @ShellMethod(key = "clear", value = "Очистить активные заказы")
    public String clearOrders() {
        orderService.getAllOrders().clear();
        tableService.getAllTables().forEach(t -> t.setStatus(TableStatusEntity.FREE));
        currentOrder = null;
        return OutputFormatter.success("Активные заказы очищены");
    }

    private String normalizeRole(String roleInput) {
        return switch (roleInput.toLowerCase()) {
            case "официант", "waiter" -> StaffRolesEntity.WAITER.getValue();
            case "повар", "chef" -> StaffRolesEntity.CHEF.getValue();
            case "менеджер", "manager" -> StaffRolesEntity.MANAGER.getValue();
            default -> null;
        };
    }
}
