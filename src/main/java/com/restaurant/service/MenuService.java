package com.restaurant.service;

import com.restaurant.entity.MenuItemEntity;
import com.restaurant.repository.MenuRepository;

import java.util.List;
import java.util.Optional;

public class MenuService {
    private final MenuRepository menuRepository;

    public MenuService(MenuRepository menuRepository) {
        this.menuRepository = menuRepository;
    }

    public List<MenuItemEntity> getAllMenuItems() {
        return menuRepository.findAll();
    }

    public Optional<MenuItemEntity> getMenuItemById(String id) {
        return menuRepository.findById(id);
    }

    public void addMenuItem(MenuItemEntity item) {
        menuRepository.save(item);
    }

    public void updateMenuItem(String id, String name, double price) {
        menuRepository.findById(id).ifPresent(item -> {
            item.setName(name);
            item.setPrice(price);
            menuRepository.save(item);
        });
    }

    public void deleteMenuItem(String id) {
        menuRepository.deleteById(id);
    }

    public boolean menuExists(String id) {
        return menuRepository.existsById(id);
    }
}
