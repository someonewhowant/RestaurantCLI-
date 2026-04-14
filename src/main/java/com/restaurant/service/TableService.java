package com.restaurant.service;

import com.restaurant.entity.TableEntity;
import com.restaurant.entity.TableStatusEntity;
import com.restaurant.repository.TableRepository;

import java.util.List;
import java.util.Optional;

public class TableService {
    private final TableRepository tableRepository;

    public TableService(TableRepository tableRepository) {
        this.tableRepository = tableRepository;
    }

    public List<TableEntity> getAllTables() {
        return tableRepository.findAll();
    }

    public Optional<TableEntity> getTableById(String id) {
        return tableRepository.findById(id);
    }

    public List<TableEntity> getFreeTables() {
        return tableRepository.findByStatus(TableStatusEntity.FREE);
    }

    public List<TableEntity> getOccupiedTables() {
        return tableRepository.findByStatus(TableStatusEntity.OCCUPIED);
    }

    public void addTable(TableEntity table) {
        tableRepository.save(table);
    }

    public void updateTableStatus(String tableId, TableStatusEntity status) {
        tableRepository.updateStatus(tableId, status);
    }

    public boolean isTableFree(String tableId) {
        return tableRepository.findById(tableId)
                .map(t -> t.getStatus() == TableStatusEntity.FREE)
                .orElse(false);
    }
}
