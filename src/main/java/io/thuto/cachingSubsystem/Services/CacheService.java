package io.thuto.cachingSubsystem.Services;

import io.thuto.cachingSubsystem.Models.DTO.CacheRequest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Service
public class CacheService {

    private final RedisTemplate<String, Object> redisTemplate; // RedisTemplate configured for String keys, Object values

    public CacheService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }
    public void store(String cacheName, String key, Object value, Long ttlSeconds) {
        String fullKey = getFullKey(cacheName, key);
        redisTemplate.opsForValue().set(fullKey, value);
        if (ttlSeconds != null && ttlSeconds > 0) {
            redisTemplate.expire(fullKey, ttlSeconds, TimeUnit.SECONDS);
        }
    }

    public void store(CacheRequest request) {
        store(request.getCacheName(), request.getKey(), request.getValue(), request.getTtlSeconds());
    }

    public <T> Optional<T> retrieve(String cacheName, String key, Class<T> valueType) {
        String fullKey = getFullKey(cacheName, key);
        Object cachedValue = redisTemplate.opsForValue().get(fullKey);
        if (valueType.isInstance(cachedValue)) {
            return Optional.of(valueType.cast(cachedValue));
        }
        return Optional.empty();
    }

    public Boolean invalidate(String cacheName, String key) {
        String fullKey = getFullKey(cacheName, key);
        return redisTemplate.delete(fullKey);
    }

    public void invalidateAllInCache(String cacheName) {
        Set<String> keys = redisTemplate.keys(cacheName + ":*");
        if (!keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }


    public void invalidateAllCaches() {

        assert redisTemplate.getConnectionFactory() != null;
        Set<String> keys = redisTemplate.keys("*");
        if (!keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    private String getFullKey(String cacheName, String key) {
        return cacheName + ":" + key;
    }

    public Set<String> getKeysInCache(String cacheName) {

        return redisTemplate.keys(cacheName + ":*");
    }
}