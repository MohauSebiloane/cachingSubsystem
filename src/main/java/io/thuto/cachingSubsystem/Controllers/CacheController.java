package io.thuto.cachingSubsystem.Controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
// Groups all endpoints in this controller under a single "tag" in the Swagger UI
@Tag(name = "Cache Management API", description = "APIs for storing, retrieving, and invalidating cache data")
public class CacheController {

    private final CacheService cacheService;

    public CacheController(CacheService cacheService) {
        this.cacheService = cacheService;
    }

    @Operation(summary = "Store an item in the cache", description = "Stores a key-value pair in a specified cache with an optional TTL.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Item successfully stored in the cache", content = @Content)
    })
    @PostMapping("/store")
    public ResponseEntity<Void> storeCacheItem(@Valid @RequestBody CacheRequest request) {
        cacheService.store(request);
        return new ResponseEntity<>(HttpStatus.CREATED); // 201 Created
    }

    @Operation(summary = "Retrieve an item from a cache", description = "Fetches a cached value using its cache name and key.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the item"),
            @ApiResponse(responseCode = "404", description = "Item not found in the cache", content = @Content)
    })
    @GetMapping("/retrieve/{cacheName}/{key}")
    public ResponseEntity<Object> retrieveCacheItem(
            @Parameter(description = "The name of the cache to retrieve from.", required = true) @PathVariable String cacheName,
            @Parameter(description = "The key of the item to retrieve.", required = true) @PathVariable String key) {

        Optional<Object> cachedValue = cacheService.retrieve(cacheName, key, Object.class);
        return cachedValue
                .map(value -> new ResponseEntity<>(value, HttpStatus.OK)) // 200 OK
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Cache item not found for cacheName: " + cacheName + ", key: " + key)); // 404 Not Found
    }

    @Operation(summary = "Invalidate a single cache item", description = "Removes a specific key-value pair from a cache.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Item successfully invalidated", content = @Content),
            @ApiResponse(responseCode = "404", description = "Item not found or could not be invalidated", content = @Content)
    })
    @DeleteMapping("/invalidate/{cacheName}/{key}")
    public ResponseEntity<Void> invalidateCacheItem(
            @Parameter(description = "The name of the cache.", required = true) @PathVariable String cacheName,
            @Parameter(description = "The key of the item to invalidate.", required = true) @PathVariable String key) {
        Boolean deleted = cacheService.invalidate(cacheName, key);
        if (deleted != null && deleted) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT); // 204 No Content
        } else {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Cache item not found or could not be invalidated for cacheName: " + cacheName + ", key: " + key);
        }
    }

    @Operation(summary = "Invalidate all items in a specific cache", description = "Clears all entries from a single, specified cache.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Cache successfully cleared", content = @Content)
    })
    @DeleteMapping("/invalidateAll/{cacheName}")
    public ResponseEntity<Void> invalidateAllInCache(
            @Parameter(description = "The name of the cache to clear.", required = true) @PathVariable String cacheName) {
        cacheService.invalidateAllInCache(cacheName);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Operation(summary = "Invalidate all caches", description = "Clears all data from every cache managed by the service.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "All caches successfully cleared", content = @Content)
    })
    @DeleteMapping("/invalidateAll")
    public ResponseEntity<Void> invalidateAllCaches() {
        cacheService.invalidateAllCaches();
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @Operation(summary = "Get all keys from a cache", description = "Retrieves a set of all keys currently present in a specified cache.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successfully retrieved the keys")
    })
    @GetMapping("/keys/{cacheName}")
    public ResponseEntity<Set<String>> getKeysInCache(
            @Parameter(description = "The name of the cache to get keys from.", required = true) @PathVariable String cacheName) {
        Set<String> keys = cacheService.getKeysInCache(cacheName);
        return new ResponseEntity<>(keys, HttpStatus.OK);
    }
}