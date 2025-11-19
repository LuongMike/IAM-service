package com.team4.LaboratoryManagement.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;

/**
 * Redis entity representing a blacklisted access token.
 * When a user logs out, their access token is added to this blacklist
 * to prevent its reuse until it naturally expires.
 * The TTL automatically removes expired entries from Redis.
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@RedisHash("BlacklistedAccessToken")
@Builder
public class BlacklistedAccessToken {
    @Id
    private String jwtId;

    /**
     * Time-to-live in seconds. Redis will automatically delete this entry after expiration.
     */
    @TimeToLive
    private Long timeToLiveSeconds;
}
