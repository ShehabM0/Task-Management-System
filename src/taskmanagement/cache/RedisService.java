package taskmanagement.cache;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class RedisService {
    private final RedisTemplate<Object, Object> redisTemplate;

    public RedisService(RedisTemplate<Object, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void revokeToken(String tokenId, Instant expiresAt) {
        Duration ttl = Duration.between(Instant.now(), expiresAt);
        if(!ttl.isPositive())
            return;

        put("jwt:revoked:" + tokenId, "true", ttl);
    }

    public boolean isTokenRevoked(String tokenId) {
        return containsKey("jwt:revoked:" + tokenId);
    }

    public void put(String key, Object value, Duration ttl) {
        redisTemplate.opsForValue().set(key, value, ttl);
    }

    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    public Boolean containsKey(String key) {
        return redisTemplate.hasKey(key);
    }
}
