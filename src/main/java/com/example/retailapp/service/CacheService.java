package com.example.retailapp.service;

import com.example.retailapp.model.Product;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CacheService {

    private final ReactiveRedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Mono<List<Product>> getCachedProducts(String cacheKey) {
        return redisTemplate.opsForValue()
                .get(cacheKey)
                .cast(String.class)
                .map(json -> {
                    try {
                        return objectMapper.readValue(json, new TypeReference<List<Product>>() {});
                    } catch (Exception e) {
                        log.error("Error deserializing cached products", e);
                        return null;
                    }
                })
                .filter(list -> list != null && !list.isEmpty())
                .doOnNext(products -> log.info("Cache hit for key: {}", cacheKey))
                .onErrorResume(error -> {
                    log.debug("Cache miss for key: {}", cacheKey);
                    return Mono.empty();
                });
    }

    public Mono<Void> cacheProducts(String cacheKey, List<Product> products) {
        try {
            String json = objectMapper.writeValueAsString(products);
            return redisTemplate.opsForValue()
                    .set(cacheKey, json, Duration.ofMinutes(60))
                    .doOnSuccess(result -> {
                        if (result) {
                            log.info("Cached products for key: {} with {} items", cacheKey, products.size());
                        }
                    })
                    .then();
        } catch (Exception e) {
            log.error("Error serializing products for cache", e);
            return Mono.empty();
        }
    }

    public Mono<Product> getCachedProduct(String cacheKey) {
        return redisTemplate.opsForValue()
                .get(cacheKey)
                .cast(String.class)
                .map(json -> {
                    try {
                        return objectMapper.readValue(json, Product.class);
                    } catch (Exception e) {
                        log.error("Error deserializing cached product", e);
                        return null;
                    }
                })
                .filter(product -> product != null)
                .doOnNext(product -> log.info("Cache hit for key: {}", cacheKey))
                .onErrorResume(error -> {
                    log.debug("Cache miss for key: {}", cacheKey);
                    return Mono.empty();
                });
    }

    public Mono<Void> cacheProduct(String cacheKey, Product product) {
        try {
            String json = objectMapper.writeValueAsString(product);
            return redisTemplate.opsForValue()
                    .set(cacheKey, json, Duration.ofMinutes(60))
                    .doOnSuccess(result -> {
                        if (result) {
                            log.info("Cached product for key: {} - {}", cacheKey, product.getName());
                        }
                    })
                    .then();
        } catch (Exception e) {
            log.error("Error serializing product for cache", e);
            return Mono.empty();
        }
    }
}

