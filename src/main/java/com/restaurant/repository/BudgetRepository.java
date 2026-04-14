package com.restaurant.repository;

import com.restaurant.entity.BudgetEntity.BudgetRecordEntity;
import java.util.List;

public interface BudgetRepository {
    List<BudgetRecordEntity> findAll();
    List<BudgetRecordEntity> findByCategory(String category);
    List<BudgetRecordEntity> findByDateRange(String startDate, String endDate);
    void save(BudgetRecordEntity record);
    void saveAll(List<BudgetRecordEntity> records);
    void deleteById(String id);
}
