package io.thuto.cachingSubsystem.Controllers;

import io.thuto.cachingSubsystem.Models.DTO.CacheRequest;
import io.thuto.cachingSubsystem.Services.CacheService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/api/cache")
public class CacheController {

    private final CacheService cacheService;

    public CacheController(CacheService cacheService) {
        this.cacheService = cacheService;
    }


    @PostMapping("/store")
    public ResponseEntity<Void> storeCacheItem(@Valid @RequestBody CacheRequest request) {
        cacheService.store(request);
        return new ResponseEntity<>(HttpStatus.CREATED); // 201 Created
    }


    @GetMapping("/retrieve/{cacheName}/{key}")
    public ResponseEntity<Object> retrieveCacheItem(
            @PathVariable String cacheName,
            @PathVariable String key) {

        Optional<Object> cachedValue = cacheService.retrieve(cacheName, key, Object.class);
        return cachedValue
                .map(value -> new ResponseEntity<>(value, HttpStatus.OK)) // 200 OK
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Cache item not found for cacheName: " + cacheName + ", key: " + key)); // 404 Not Found
    }


    @DeleteMapping("/invalidate/{cacheName}/{key}")
    public ResponseEntity<Void> invalidateCacheItem(
            @PathVariable String cacheName,
            @PathVariable String key) {
        Boolean deleted = cacheService.invalidate(cacheName, key);
        if (deleted != null && deleted) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT); // 204 No Content
        } else {
            // Return 404 if the key didn't exist, or 500 if deletion failed for another reason
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Cache item not found or could not be invalidated for cacheName: " + cacheName + ", key: " + key);
        }
    }

    @DeleteMapping("/invalidateAll/{cacheName}")
    public ResponseEntity<Void> invalidateAllInCache(@PathVariable String cacheName) {
        cacheService.invalidateAllInCache(cacheName);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @DeleteMapping("/invalidateAll")
    public ResponseEntity<Void> invalidateAllCaches() {
        cacheService.invalidateAllCaches();
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/keys/{cacheName}")
    public ResponseEntity<Set<String>> getKeysInCache(@PathVariable String cacheName) {
        Set<String> keys = cacheService.getKeysInCache(cacheName);
        return new ResponseEntity<>(keys, HttpStatus.OK);
    }
}