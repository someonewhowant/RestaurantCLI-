package com.restaurant.entity;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class BudgetEntity {
    private List<BudgetRecordEntity> records;
    private double balance;

    public BudgetEntity() {
        this.records = new ArrayList<>();
        this.balance = 0;
    }

    public BudgetRecordEntity addIncome(String description, double amount, String category) {
        BudgetRecordEntity record = new BudgetRecordEntity("inc-" + System.currentTimeMillis(), "income", description, amount, category);
        records.add(record);
        balance += amount;
        return record;
    }

    public BudgetRecordEntity addExpense(String description, double amount, String category) {
        BudgetRecordEntity record = new BudgetRecordEntity("exp-" + System.currentTimeMillis(), "expense", description, amount, category);
        records.add(record);
        balance -= amount;
        return record;
    }

    public double getBalance() {
        return balance;
    }

    public List<BudgetRecordEntity> getAllRecords() {
        return records.stream()
                .sorted(Comparator.comparing(BudgetRecordEntity::getDate).reversed())
                .collect(Collectors.toList());
    }

    public List<BudgetRecordEntity> getRecordsByCategory(String category) {
        return records.stream()
                .filter(r -> r.getCategory().equals(category))
                .collect(Collectors.toList());
    }

    public Map<String, CategoryStatsEntity> getCategoryStats() {
        Map<String, CategoryStatsEntity> stats = new HashMap<>();
        for (BudgetRecordEntity record : records) {
            CategoryStatsEntity cs = stats.computeIfAbsent(record.getCategory(), k -> new CategoryStatsEntity());
            if ("income".equals(record.getType())) {
                cs.income += record.getAmount();
            } else {
                cs.expense += record.getAmount();
            }
        }
        return stats;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public List<BudgetRecordEntity> getRecords() {
        return records;
    }

    public void setRecords(List<BudgetRecordEntity> records) {
        this.records = records;
    }

    public static class BudgetRecordEntity {
        private String id;
        private String type;
        private String description;
        private double amount;
        private String category;
        private String date;

        public BudgetRecordEntity(String id, String type, String description, double amount, String category) {
            this.id = id;
            this.type = type;
            this.description = description;
            this.amount = amount;
            this.category = category;
            this.date = LocalDateTime.now().toString();
        }

        public String getId() { return id; }
        public String getType() { return type; }
        public String getDescription() { return description; }
        public double getAmount() { return amount; }
        public String getCategory() { return category; }
        public String getDate() { return date; }

        public void setDate(String date) { this.date = date; }
    }

    public static class CategoryStatsEntity {
        public double income = 0;
        public double expense = 0;
    }
}
