package com.restaurant.service;

import com.restaurant.entity.BudgetEntity;
import com.restaurant.entity.BudgetEntity.BudgetRecordEntity;
import com.restaurant.entity.BudgetEntity.CategoryStatsEntity;
import com.restaurant.repository.BudgetRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class BudgetService {
    private final BudgetRepository budgetRepository;
    private final BudgetEntity budget;

    public BudgetService(BudgetRepository budgetRepository) {
        this.budgetRepository = budgetRepository;
        this.budget = new BudgetEntity();
        loadBudget();
    }

    private void loadBudget() {
        List<BudgetRecordEntity> records = budgetRepository.findAll();
        double balance = 0;
        for (BudgetRecordEntity r : records) {
            if ("income".equals(r.getType())) balance += r.getAmount();
            else balance -= r.getAmount();
        }
        budget.setRecords(records);
        budget.setBalance(balance);
    }

    public BudgetEntity getBudget() {
        return budget;
    }

    public double getBalance() {
        return budget.getBalance();
    }

    public List<BudgetRecordEntity> getAllRecords() {
        return budget.getAllRecords();
    }

    public Map<String, CategoryStatsEntity> getCategoryStats() {
        return budget.getCategoryStats();
    }

    public void addExpense(String description, double amount, String category) {
        BudgetRecordEntity record = budget.addExpense(description, Math.round(amount * 100.0) / 100.0, category);
        budgetRepository.save(record);
    }

    public void addIncome(String description, double amount, String category) {
        BudgetRecordEntity record = budget.addIncome(description, Math.round(amount * 100.0) / 100.0, category);
        budgetRepository.save(record);
    }

    public List<BudgetRecordEntity> getRecordsByCategory(String category) {
        return budget.getRecordsByCategory(category);
    }

    public TodayStats getTodaySalesStats() {
        String today = LocalDate.now().toString();
        TodayStats stats = new TodayStats();
        stats.date = today;

        List<BudgetRecordEntity> todayIncomes = budget.getRecordsByCategory("Продажи").stream()
            .filter(r -> r.getDate().startsWith(today))
            .toList();

        stats.orders = todayIncomes.size();
        stats.total = Math.round(todayIncomes.stream().mapToDouble(BudgetRecordEntity::getAmount).sum() * 100.0) / 100.0;
        stats.topItems = List.of();

        return stats;
    }

    public void saveAllRecords() {
        budgetRepository.saveAll(budget.getRecords());
    }

    public static class TodayStats {
        public String date;
        public int orders;
        public double total;
        public List<Map.Entry<String, Integer>> topItems;
    }
}
