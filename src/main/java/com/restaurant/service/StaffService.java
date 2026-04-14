package com.restaurant.service;

import com.restaurant.entity.StaffEntity;
import com.restaurant.repository.StaffRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class StaffService {
    private final StaffRepository staffRepository;

    public StaffService(StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
    }

    public List<StaffEntity> getAllStaff() {
        return staffRepository.findAll();
    }

    public Optional<StaffEntity> getStaffById(String id) {
        return staffRepository.findById(id);
    }

    public List<StaffEntity> getStaffByRole(String role) {
        return staffRepository.findByRole(role);
    }

    public List<StaffEntity> getAvailableWaiters() {
        return staffRepository.findByRole("Официант");
    }

    public StaffEntity addStaff(String name, String role) {
        String id = "staff-" + (System.currentTimeMillis() % 1000000);
        StaffEntity staff = new StaffEntity(id, name, role);
        staffRepository.save(staff);
        return staff;
    }

    public StaffEntity fireStaff(String staffId) {
        Optional<StaffEntity> staffOpt = staffRepository.findById(staffId);
        if (staffOpt.isPresent()) {
            StaffEntity staff = staffOpt.get();
            staffRepository.deleteById(staffId);
            return staff;
        }
        
        // Try partial match
        return getAllStaff().stream()
                .filter(s -> s.getId().endsWith(staffId))
                .findFirst()
                .map(s -> {
                    staffRepository.deleteById(s.getId());
                    return s;
                })
                .orElse(null);
    }

    public boolean staffExists(String id) {
        return staffRepository.existsById(id);
    }

    public void saveAll(Collection<StaffEntity> staffList) {
        staffRepository.saveAll(staffList);
    }
}
