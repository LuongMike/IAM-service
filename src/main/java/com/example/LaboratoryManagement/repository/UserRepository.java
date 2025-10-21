package com.example.LaboratoryManagement.repository;

import com.example.LaboratoryManagement.dto.request.UserRequest;
import com.example.LaboratoryManagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String username);
    Optional<User> findByEmail(String username);
    List<User> findByUserIsActivedTrue();

}
