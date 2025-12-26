package com.example.retailapp.service;

import com.example.retailapp.model.Product;
import com.example.retailapp.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;
    private final CacheService cacheService;

    public Mono<Product> getProductsByName(String name) {
        String cacheKey = "productByName:" + name.toLowerCase();
        
        return cacheService.getCachedProduct(cacheKey)
                .switchIfEmpty(
                        productRepository.findByNameIgnoreCase(name)
                                .doOnNext(product -> {
                                    log.info("Fetching product by name '{}' from MongoDB. Found: {}", name, product.getName());
                                    cacheService.cacheProduct(cacheKey, product).subscribe();
                                })
                                .switchIfEmpty(Mono.defer(() -> {
                                    log.warn("No product found with name '{}'", name);
                                    return Mono.empty();
                                }))
                );
    }

    public Flux<Product> getProductsByCategory(String category) {
        String cacheKey = "productsByCategory:" + category.toLowerCase();
        
        return cacheService.getCachedProducts(cacheKey)
                .flatMapMany(Flux::fromIterable)
                .switchIfEmpty(
                        productRepository.findByCategoryIgnoreCase(category)
                                .collectList()
                                .doOnNext(products -> {
                                    log.info("Fetching products by category '{}' from MongoDB. Found {} products", category, products.size());
                                    cacheService.cacheProducts(cacheKey, products).subscribe();
                                })
                                .flatMapMany(Flux::fromIterable)
                );
    }
}

