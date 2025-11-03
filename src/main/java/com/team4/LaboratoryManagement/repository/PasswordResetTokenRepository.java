package com.team4.LaboratoryManagement.repository;

import com.team4.LaboratoryManagement.model.PasswordResetToken;
import com.team4.LaboratoryManagement.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByToken(String token);
    Optional<PasswordResetToken> findByUser(User user);
}
