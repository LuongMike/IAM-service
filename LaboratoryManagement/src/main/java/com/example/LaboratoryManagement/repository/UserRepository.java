package com.example.LaboratoryManagement.repository;

import com.example.LaboratoryManagement.dto.request.UserRequest;
import com.example.LaboratoryManagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByUsername(String username);
    Optional<User> findByUsername(String username);
}
