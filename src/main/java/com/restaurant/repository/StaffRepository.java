package com.restaurant.repository;

import com.restaurant.entity.StaffEntity;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface StaffRepository {
    List<StaffEntity> findAll();
    Optional<StaffEntity> findById(String id);
    List<StaffEntity> findByRole(String role);
    void save(StaffEntity staff);
    void saveAll(Collection<StaffEntity> staffList);
    void deleteById(String id);
    boolean existsById(String id);
}
