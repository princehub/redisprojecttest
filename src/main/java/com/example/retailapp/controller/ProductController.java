package com.example.retailapp.controller;

import com.example.retailapp.model.Product;
import com.example.retailapp.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/name/{name}")
    public Mono<ResponseEntity<Product>> getProductsByName(@PathVariable String name) {
        return productService.getProductsByName(name)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping("/category/{category}")
    public Mono<ResponseEntity<Flux<Product>>> getProductsByCategory(@PathVariable String category) {
        Flux<Product> products = productService.getProductsByCategory(category);
        return products.collectList()
                .map(list -> ResponseEntity.ok(Flux.fromIterable(list)));
    }
}

