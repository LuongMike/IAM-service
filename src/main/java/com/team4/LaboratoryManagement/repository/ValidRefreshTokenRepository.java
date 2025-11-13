package com.team4.LaboratoryManagement.repository;

import com.team4.LaboratoryManagement.model.User;
import com.team4.LaboratoryManagement.model.ValidRefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ValidRefreshTokenRepository extends JpaRepository<ValidRefreshToken, Long> {

    Optional<ValidRefreshToken> findByJwtId(String jwtId);

    List<ValidRefreshToken> findAllByUser(User user);

    @Modifying
    @Query("DELETE FROM ValidRefreshToken v WHERE v.user = :user")
    int deleteAllByUser(User user);
}
