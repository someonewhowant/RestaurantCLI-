package com.restaurant.config;

import com.restaurant.db.DatabaseInitializer;
import com.restaurant.repository.*;
import com.restaurant.repository.impl.*;
import com.restaurant.service.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RestaurantConfig {

    private static final String DB_PATH = "restaurant.db";

    @Bean
    public DatabaseInitializer databaseInitializer() {
        return new DatabaseInitializer(DB_PATH);
    }

    @Bean
    public MenuRepository menuRepository() {
        return new JdbcMenuRepository(DB_PATH);
    }

    @Bean
    public TableRepository tableRepository() {
        return new JdbcTableRepository(DB_PATH);
    }

    @Bean
    public InventoryRepository inventoryRepository() {
        return new JdbcInventoryRepository(DB_PATH);
    }

    @Bean
    public StaffRepository staffRepository() {
        return new JdbcStaffRepository(DB_PATH);
    }

    @Bean
    public BudgetRepository budgetRepository() {
        return new JdbcBudgetRepository(DB_PATH);
    }

    @Bean
    public RecipeRepository recipeRepository() {
        return new JdbcRecipeRepository(DB_PATH);
    }

    @Bean
    public OrderRepository orderRepository(MenuRepository menuRepository) {
        return new JdbcOrderRepository(DB_PATH, menuRepository.findAll());
    }

    @Bean
    public MenuService menuService(MenuRepository menuRepository) {
        return new MenuService(menuRepository);
    }

    @Bean
    public TableService tableService(TableRepository tableRepository) {
        return new TableService(tableRepository);
    }

    @Bean
    public InventoryService inventoryService(InventoryRepository inventoryRepository) {
        return new InventoryService(inventoryRepository);
    }

    @Bean
    public StaffService staffService(StaffRepository staffRepository) {
        return new StaffService(staffRepository);
    }

    @Bean
    public BudgetService budgetService(BudgetRepository budgetRepository) {
        return new BudgetService(budgetRepository);
    }

    @Bean
    public RecipeService recipeService(RecipeRepository recipeRepository) {
        return new RecipeService(recipeRepository);
    }

    @Bean
    public OrderService orderService(OrderRepository orderRepository,
                                     MenuService menuService,
                                     RecipeService recipeService,
                                     InventoryService inventoryService) {
        return new OrderService(orderRepository, menuService, recipeService, inventoryService);
    }
}
