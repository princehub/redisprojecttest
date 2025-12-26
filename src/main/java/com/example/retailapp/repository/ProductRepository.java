package com.example.retailapp.repository;

import com.example.retailapp.model.Product;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ProductRepository extends ReactiveMongoRepository<Product, String> {
    Mono<Product> findByNameIgnoreCase(String name);
    Flux<Product> findByCategoryIgnoreCase(String category);
}

