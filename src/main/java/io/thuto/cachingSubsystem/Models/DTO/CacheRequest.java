package io.thuto.cachingSubsystem.Models.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

public class CacheRequest implements Serializable {

    @NotBlank(message = "Cache name cannot be empty")
    private String cacheName;

    @NotBlank(message = "Key cannot be empty")
    private String key;
    @NotNull(message = "Value cannot be null")
    private Object value;

    private Long ttlSeconds; // Time-to-live in seconds (optional)

    public CacheRequest() {}

    public CacheRequest(String cacheName, String key, Object value, Long ttlSeconds) {
        this.cacheName = cacheName;
        this.key = key;
        this.value = value;
        this.ttlSeconds = ttlSeconds;
    }

    public String getCacheName() { return cacheName; }
    public void setCacheName(String cacheName) { this.cacheName = cacheName; }

    public String getKey() { return key; }
    public void setKey(String key) { this.key = key; }

    public Object getValue() { return value; }
    public void setValue(Object value) { this.value = value; }

    public Long getTtlSeconds() { return ttlSeconds; }
    public void setTtlSeconds(Long ttlSeconds) { this.ttlSeconds = ttlSeconds; }
}