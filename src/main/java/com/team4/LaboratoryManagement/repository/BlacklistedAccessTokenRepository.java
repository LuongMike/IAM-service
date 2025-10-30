package com.team4.LaboratoryManagement.repository;

import com.team4.LaboratoryManagement.model.BlacklistedAccessToken;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BlacklistedAccessTokenRepository extends CrudRepository<BlacklistedAccessToken, String> {
}
