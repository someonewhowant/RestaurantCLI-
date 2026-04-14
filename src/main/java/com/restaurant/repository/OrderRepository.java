package com.restaurant.repository;

import com.restaurant.entity.OrderEntity;
import com.restaurant.entity.OrderStatusEntity;
import java.util.List;
import java.util.Optional;

public interface OrderRepository {
    List<OrderEntity> findAll();
    List<OrderEntity> findByStatus(OrderStatusEntity status);
    Optional<OrderEntity> findById(String id);
    void save(OrderEntity order);
    void saveAll(List<OrderEntity> orders);
    void deleteById(String id);
    boolean existsById(String id);
}
