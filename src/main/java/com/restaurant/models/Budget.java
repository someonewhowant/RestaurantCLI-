package com.restaurant.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Budget {
    private List<BudgetRecord> records;
    private double balance;

    public static class BudgetRecord {
        private String id;
        private String type; // income, expense
        private String description;
        private double amount;
        private String category;
        private String date;

        public BudgetRecord(String id, String type, String description, double amount, String category) {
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

    public Budget() {
        this.records = new ArrayList<>();
        this.balance = 0;
    }

    public BudgetRecord addIncome(String description, double amount, String category) {
        BudgetRecord record = new BudgetRecord("inc-" + System.currentTimeMillis(), "income", description, amount, category);
        records.add(record);
        balance += amount;
        return record;
    }

    public BudgetRecord addExpense(String description, double amount, String category) {
        BudgetRecord record = new BudgetRecord("exp-" + System.currentTimeMillis(), "expense", description, amount, category);
        records.add(record);
        balance -= amount;
        return record;
    }

    public double getBalance() {
        return balance;
    }

    public List<BudgetRecord> getAllRecords() {
        return records.stream()
                .sorted(Comparator.comparing(BudgetRecord::getDate).reversed())
                .collect(Collectors.toList());
    }

    public List<BudgetRecord> getRecordsByCategory(String category) {
        return records.stream()
                .filter(r -> r.getCategory().equals(category))
                .collect(Collectors.toList());
    }

    public Map<String, CategoryStats> getCategoryStats() {
        Map<String, CategoryStats> stats = new HashMap<>();
        for (BudgetRecord record : records) {
            CategoryStats cs = stats.computeIfAbsent(record.getCategory(), k -> new CategoryStats());
            if ("income".equals(record.getType())) {
                cs.income += record.getAmount();
            } else {
                cs.expense += record.getAmount();
            }
        }
        return stats;
    }

    public static class CategoryStats {
        public double income = 0;
        public double expense = 0;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public List<BudgetRecord> getRecords() {
        return records;
    }

    public void setRecords(List<BudgetRecord> records) {
        this.records = records;
    }
}
