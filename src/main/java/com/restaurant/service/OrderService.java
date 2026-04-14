package com.restaurant.service;

import com.restaurant.entity.*;
import com.restaurant.entity.OrderEntity.OrderItemEntity;
import com.restaurant.entity.RecipeEntity.IngredientRequirementEntity;
import com.restaurant.repository.OrderRepository;

import java.util.*;

public class OrderService {
    private final OrderRepository orderRepository;
    private final MenuService menuService;
    private final RecipeService recipeService;
    private final InventoryService inventoryService;

    public OrderService(OrderRepository orderRepository, MenuService menuService, 
                       RecipeService recipeService, InventoryService inventoryService) {
        this.orderRepository = orderRepository;
        this.menuService = menuService;
        this.recipeService = recipeService;
        this.inventoryService = inventoryService;
    }

    public List<OrderEntity> getAllOrders() {
        return orderRepository.findAll();
    }

    public Optional<OrderEntity> getOrderById(String id) {
        return orderRepository.findById(id);
    }

    public OrderEntity createOrder(String tableId, String waiterId) {
        String id = "order-" + System.nanoTime();
        OrderEntity order = new OrderEntity(id, tableId, waiterId);
        orderRepository.save(order);
        return order;
    }

    public boolean addItemToOrder(String orderId, String menuItemId, int quantity) {
        Optional<OrderEntity> orderOpt = orderRepository.findById(orderId);
        Optional<MenuItemEntity> menuItemOpt = menuService.getMenuItemById(menuItemId);
        
        if (orderOpt.isEmpty() || menuItemOpt.isEmpty()) return false;

        OrderEntity order = orderOpt.get();
        MenuItemEntity menuItem = menuItemOpt.get();

        // Check recipe and warn about insufficient ingredients
        Optional<RecipeEntity> recipeOpt = recipeService.getRecipeByDishId(menuItemId);
        if (recipeOpt.isPresent()) {
            RecipeEntity recipe = recipeOpt.get();
            for (IngredientRequirementEntity req : recipe.getIngredients()) {
                if (!inventoryService.hasEnough(req.getIngredientId(), req.getQuantity() * quantity)) {
                    System.out.println("\u001B[33m⚠ ВНИМАНИЕ: Недостаточно " + req.getIngredientId() + "\u001B[0m");
                }
            }
        }

        order.addItem(menuItem, quantity);
        orderRepository.save(order);
        return true;
    }

    public double closeOrder(String orderId) {
        Optional<OrderEntity> orderOpt = orderRepository.findById(orderId);
        if (orderOpt.isEmpty()) return 0;

        OrderEntity order = orderOpt.get();
        Map<String, Double> needed = new HashMap<>();

        // Calculate required ingredients
        for (OrderItemEntity item : order.getItems()) {
            Optional<RecipeEntity> recipeOpt = recipeService.getRecipeByDishId(item.getMenuItemId());
            if (recipeOpt.isPresent()) {
                RecipeEntity recipe = recipeOpt.get();
                for (IngredientRequirementEntity req : recipe.getIngredients()) {
                    needed.put(req.getIngredientId(), 
                        needed.getOrDefault(req.getIngredientId(), 0.0) + (req.getQuantity() * item.getQuantity()));
                }
            }
        }

        // Check if we have enough ingredients
        for (Map.Entry<String, Double> entry : needed.entrySet()) {
            if (!inventoryService.hasEnough(entry.getKey(), entry.getValue())) {
                System.out.println("\u001B[31m⛔ ОШИБКА ЗАКРЫТИЯ: Не хватает ингредиента " + entry.getKey() + "\u001B[0m");
                return 0;
            }
        }

        // Deduct ingredients
        for (Map.Entry<String, Double> entry : needed.entrySet()) {
            inventoryService.deduct(entry.getKey(), entry.getValue());
        }

        // Close order
        double total = Math.round(order.getTotalPrice() * 100.0) / 100.0;
        order.close(total);
        orderRepository.deleteById(orderId);

        return total;
    }

    public void deleteOrder(String orderId) {
        orderRepository.deleteById(orderId);
    }

    public boolean orderExists(String id) {
        return orderRepository.existsById(id);
    }

    public List<RecipeReportItem> getRecipeReport() {
        List<RecipeReportItem> report = new ArrayList<>();
        List<RecipeEntity> recipes = recipeService.getAllRecipes();
        List<MenuItemEntity> menu = menuService.getAllMenuItems();

        for (RecipeEntity recipe : recipes) {
            String dishId = recipe.getDishId();
            Optional<MenuItemEntity> dishOpt = menu.stream()
                    .filter(m -> m.getId().equals(dishId))
                    .findFirst();
            
            if (dishOpt.isEmpty()) continue;

            MenuItemEntity dish = dishOpt.get();
            RecipeReportItem item = new RecipeReportItem();
            item.dishName = dish.getName();
            item.ingredients = new ArrayList<>();

            for (IngredientRequirementEntity req : recipe.getIngredients()) {
                Optional<InventoryItemEntity> invItemOpt = inventoryService.getItemById(req.getIngredientId());
                RecipeReportItem.IngredientInfo info = new RecipeReportItem.IngredientInfo();
                info.name = invItemOpt.map(InventoryItemEntity::getName).orElse(req.getIngredientId());
                info.id = req.getIngredientId();
                info.qty = req.getQuantity();
                info.unit = invItemOpt.map(InventoryItemEntity::getUnit).orElse("");
                item.ingredients.add(info);
            }
            report.add(item);
        }
        return report;
    }

    public static class RecipeReportItem {
        public String dishName;
        public List<IngredientInfo> ingredients;

        public static class IngredientInfo {
            public String name, id, unit;
            public double qty;
        }
    }
}
