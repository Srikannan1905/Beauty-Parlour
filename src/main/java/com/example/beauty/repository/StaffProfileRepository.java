package com.example.beauty.repository;

import com.example.beauty.model.StaffProfile;
import com.example.beauty.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface StaffProfileRepository extends JpaRepository<StaffProfile, Long> {
    List<StaffProfile> findAll();
    Optional<StaffProfile> findByUser(User user);
}
