package com.team4.LaboratoryManagement.entity.Redis;

import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.redis.core.RedisHash;

@RedisHash("users")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RedisUser  {
    @Id
    private Long id;
    private String username;
    private String accessToken;
    private String refreshToken;
}
