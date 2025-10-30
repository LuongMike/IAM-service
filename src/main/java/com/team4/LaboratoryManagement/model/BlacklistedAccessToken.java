package com.team4.LaboratoryManagement.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@RedisHash("BlacklistedAT")
@Builder
public class BlacklistedAccessToken {
    @Id
    private String jwtId;

    @TimeToLive
    private long expiredTime;
}
