package com.restaurant.repository;

import com.restaurant.entity.MenuItemEntity;
import java.util.List;
import java.util.Optional;

public interface MenuRepository {
    List<MenuItemEntity> findAll();
    Optional<MenuItemEntity> findById(String id);
    void save(MenuItemEntity menuItem);
    void saveAll(List<MenuItemEntity> menuItems);
    void deleteById(String id);
    boolean existsById(String id);
}
