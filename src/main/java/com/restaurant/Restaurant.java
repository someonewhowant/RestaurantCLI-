package com.restaurant;

import com.restaurant.db.DatabaseManager;
import com.restaurant.models.*;
import com.restaurant.services.RecipeService;
import java.util.*;

public class Restaurant {
    private String name;
    private List<MenuItem> menu;
    private List<Table> tables;
    private Map<String, Order> orders;
    private Map<String, Recipe> recipes;
    private Inventory inventory;
    private Map<String, Staff> staff;
    private Budget budget;
    private RecipeService recipeService;
    private DatabaseManager dbManager;

    public Restaurant(String name) {
        this.name = name;
        this.menu = new ArrayList<>();
        this.tables = new ArrayList<>();
        this.orders = new HashMap<>();
        this.recipes = new HashMap<>();
        this.inventory = new Inventory();
        this.staff = new HashMap<>();
        this.budget = new Budget();
        this.recipeService = new RecipeService(this.recipes);
        this.dbManager = new DatabaseManager("restaurant.db");

        loadState();
        if (menu.isEmpty()) {
            initDemoData();
        }
    }

    private void initDemoData() {
        menu.add(new MenuItem("1", "Борщ", 120));
        menu.add(new MenuItem("2", "Котлета по-киевски", 250));
        menu.add(new MenuItem("3", "Компот", 50));
        menu.add(new MenuItem("4", "Цезарь", 180));
        menu.add(new MenuItem("5", "Паста карбонара", 220));
        saveMenu();

        tables.add(new Table("t1", 4));
        tables.add(new Table("t2", 2));
        tables.add(new Table("t3", 6));
        tables.add(new Table("t4", 4));
        saveTables();

        if (inventory.getAllItems().isEmpty()) {
            inventory.addOrUpdate(new InventoryItem("beef", "Говядина", "кг", 15));
            inventory.addOrUpdate(new InventoryItem("potato", "Картофель", "кг", 40));
            inventory.addOrUpdate(new InventoryItem("beet", "Свёкла", "кг", 8));
            inventory.addOrUpdate(new InventoryItem("cabbage", "Капуста", "кг", 12));
            inventory.addOrUpdate(new InventoryItem("flour", "Мука", "кг", 10));
            saveInventory();
        }

        recipeService.createRecipe("1", "Борщ", Arrays.asList(
            new Recipe.IngredientRequirement("beet", 0.3),
            new Recipe.IngredientRequirement("potato", 0.4),
            new Recipe.IngredientRequirement("cabbage", 0.2)
        ));

        recipeService.createRecipe("2", "Котлета по-киевски", Arrays.asList(
            new Recipe.IngredientRequirement("beef", 0.25),
            new Recipe.IngredientRequirement("flour", 0.05)
        ));

        recipeService.createRecipe("3", "Компот", Arrays.asList(
            new Recipe.IngredientRequirement("beet", 0.3),
            new Recipe.IngredientRequirement("potato", 0.4),
            new Recipe.IngredientRequirement("cabbage", 0.2)
        ));
        saveRecipes();
    }

    private void loadState() {
        this.menu = dbManager.loadMenu();
        this.tables = dbManager.loadTables();
        
        List<InventoryItem> invItems = dbManager.loadInventory();
        for (InventoryItem item : invItems) {
            inventory.addOrUpdate(item);
        }
        
        List<Staff> staffList = dbManager.loadStaff();
        for (Staff s : staffList) {
            staff.put(s.getId(), s);
        }
        
        List<Budget.BudgetRecord> budgetRecords = dbManager.loadBudget();
        double balance = 0;
        for (Budget.BudgetRecord r : budgetRecords) {
            if ("income".equals(r.getType())) balance += r.getAmount();
            else balance -= r.getAmount();
        }
        budget.setRecords(budgetRecords);
        budget.setBalance(balance);
        
        List<Recipe> recipeList = dbManager.loadRecipes();
        for (Recipe r : recipeList) {
            recipes.put(r.getDishId(), r);
        }
        
        List<Order> orderList = dbManager.loadOrders(menu);
        for (Order o : orderList) {
            orders.put(o.getId(), o);
        }
    }

    public Order createOrder(String tableId, String waiterId) {
        Table table = tables.stream().filter(t -> t.getId().equals(tableId)).findFirst().orElse(null);
        if (table == null || table.getStatus() != TableStatus.FREE) return null;

        // Resolve partial waiter ID if necessary
        String resolvedWaiterId = waiterId;
        if (!staff.containsKey(waiterId)) {
            for (String id : staff.keySet()) {
                if (id.endsWith(waiterId)) {
                    resolvedWaiterId = id;
                    break;
                }
            }
        }

        table.setStatus(TableStatus.OCCUPIED);
        Order order = new Order("order-" + System.nanoTime(), tableId, resolvedWaiterId);
        orders.put(order.getId(), order);
        saveActiveOrders();
        saveTables();
        return order;
    }

    public Staff addStaff(String name, String role) {
        String id = "staff-" + (System.currentTimeMillis() % 1000000);
        Staff member = new Staff(id, name, role);
        staff.put(id, member);
        saveStaff();
        return member;
    }

    public Staff fireStaff(String staffId) {
        String foundId = null;
        if (staff.containsKey(staffId)) {
            foundId = staffId;
        } else {
            for (String id : staff.keySet()) {
                if (id.endsWith(staffId)) {
                    foundId = id;
                    break;
                }
            }
        }

        if (foundId != null) {
            Staff member = staff.remove(foundId);
            dbManager.removeStaff(foundId);
            return member;
        }
        return null;
    }

    public boolean addItemToOrder(String orderId, String menuItemId, int quantity) {
        Order order = orders.get(orderId);
        MenuItem menuItem = menu.stream().filter(m -> m.getId().equals(menuItemId)).findFirst().orElse(null);
        if (order == null || menuItem == null) return false;

        Recipe recipe = recipes.get(menuItemId);
        if (recipe != null) {
            for (Recipe.IngredientRequirement req : recipe.getIngredients()) {
                if (!inventory.hasEnough(req.getIngredientId(), req.getQuantity() * quantity)) {
                    System.out.println(com.restaurant.cli.UI.ANSI_YELLOW + "⚠ ВНИМАНИЕ: Недостаточно " + req.getIngredientId() + com.restaurant.cli.UI.ANSI_RESET);
                }
            }
        }

        order.addItem(menuItem, quantity);
        saveActiveOrders();
        return true;
    }

    public double closeOrder(String orderId) {
        Order order = orders.get(orderId);
        if (order == null) return 0;

        Map<String, Double> needed = new HashMap<>();
        for (Order.OrderItem item : order.getItems()) {
            Recipe recipe = recipes.get(item.getMenuItemId());
            if (recipe != null) {
                for (Recipe.IngredientRequirement req : recipe.getIngredients()) {
                    needed.put(req.getIngredientId(), needed.getOrDefault(req.getIngredientId(), 0.0) + (req.getQuantity() * item.getQuantity()));
                }
            }
        }

        for (Map.Entry<String, Double> entry : needed.entrySet()) {
            if (!inventory.hasEnough(entry.getKey(), entry.getValue())) {
                System.out.println(com.restaurant.cli.UI.ANSI_RED + "⛔ ОШИБКА ЗАКРЫТИЯ: Не хватает ингредиента " + entry.getKey() + com.restaurant.cli.UI.ANSI_RESET);
                return 0;
            }
        }

        for (Map.Entry<String, Double> entry : needed.entrySet()) {
            inventory.deduct(entry.getKey(), entry.getValue());
        }

        Table table = tables.stream().filter(t -> t.getId().equals(order.getTableId())).findFirst().orElse(null);
        if (table != null) table.setStatus(TableStatus.FREE);

        double total = Math.round(order.getTotalPrice() * 100.0) / 100.0;
        order.close(total);
        
        orders.remove(orderId);
        dbManager.removeOrder(orderId);
        saveTables();
        saveInventory();
        
        budget.addIncome("Заказ " + orderId.substring(Math.max(0, orderId.length()-8)), total, "Продажи");
        saveBudget();

        return total;
    }

    public com.restaurant.cli.UI.TodayStats getTodaySalesStats() {
        String today = java.time.LocalDate.now().toString();
        com.restaurant.cli.UI.TodayStats stats = new com.restaurant.cli.UI.TodayStats();
        stats.date = today;
        
        List<Budget.BudgetRecord> todayIncomes = budget.getRecordsByCategory("Продажи").stream()
            .filter(r -> r.getDate().startsWith(today))
            .collect(java.util.stream.Collectors.toList());
            
        stats.orders = todayIncomes.size();
        stats.total = Math.round(todayIncomes.stream().mapToDouble(Budget.BudgetRecord::getAmount).sum() * 100.0) / 100.0;
        stats.topItems = new ArrayList<>(); 
        
        return stats;
    }

    public List<com.restaurant.cli.UI.RecipeReportItem> getRecipeReport() {
        List<com.restaurant.cli.UI.RecipeReportItem> report = new ArrayList<>();
        for (Map.Entry<String, Recipe> entry : recipes.entrySet()) {
            String dishId = entry.getKey();
            Recipe recipe = entry.getValue();
            MenuItem dish = menu.stream().filter(m -> m.getId().equals(dishId)).findFirst().orElse(null);
            if (dish == null) continue;

            com.restaurant.cli.UI.RecipeReportItem item = new com.restaurant.cli.UI.RecipeReportItem();
            item.dishName = dish.getName();
            item.ingredients = new ArrayList<>();
            
            for (Recipe.IngredientRequirement req : recipe.getIngredients()) {
                com.restaurant.cli.UI.RecipeReportItem.IngredientInfo info = new com.restaurant.cli.UI.RecipeReportItem.IngredientInfo();
                InventoryItem invItem = inventory.getItem(req.getIngredientId());
                info.name = invItem != null ? invItem.getName() : req.getIngredientId();
                info.id = req.getIngredientId();
                info.qty = req.getQuantity();
                info.unit = invItem != null ? invItem.getUnit() : "";
                item.ingredients.add(info);
            }
            report.add(item);
        }
        return report;
    }

    public List<Staff> getAvailableWaiters() {
        return staff.values().stream()
                .filter(s -> s.getRole().equalsIgnoreCase(StaffRoles.WAITER.getValue()))
                .collect(java.util.stream.Collectors.toList());
    }

    public void addExpense(String description, double amount) {
        budget.addExpense(description, Math.round(amount * 100.0) / 100.0, "Расход");
        saveBudget();
    }

    public void addIncome(String description, double amount) {
        budget.addIncome(description, Math.round(amount * 100.0) / 100.0, "Доход");
        saveBudget();
    }


    // Methods for saving
    private void saveActiveOrders() { dbManager.saveOrders(orders.values()); }
    private void saveInventory() { dbManager.saveInventory(inventory.getAllItems()); }
    private void saveStaff() { dbManager.saveStaff(staff.values()); }
    private void saveBudget() { dbManager.saveBudget(budget.getRecords()); }
    private void saveRecipes() { dbManager.saveRecipes(recipes.values()); }
    private void saveMenu() { dbManager.saveMenu(menu); }
    private void saveTables() { dbManager.saveTables(tables); }

    // Getters
    public String getName() { return name; }
    public List<MenuItem> getMenu() { return menu; }
    public List<Table> getTables() { return tables; }
    public Map<String, Order> getOrdersMap() { return orders; }
    public Map<String, Staff> getStaffMap() { return staff; }
    public Inventory getInventory() { return inventory; }
    public Budget getBudget() { return budget; }
    public RecipeService getRecipeService() { return recipeService; }

}
