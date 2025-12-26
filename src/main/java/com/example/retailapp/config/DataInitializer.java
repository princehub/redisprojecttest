package com.example.retailapp.config;

import com.example.retailapp.model.Product;
import com.example.retailapp.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final ProductRepository productRepository;

    @Override
    public void run(String... args) {
        productRepository.count()
                .flatMap(count -> {
                    if (count == 0) {
                        log.info("Initializing database with 100 retail products with unique names...");
                        return productRepository.saveAll(generateProducts())
                                .doOnError(error -> {
                                    if (error.getMessage() != null && error.getMessage().contains("duplicate key")) {
                                        log.error("Duplicate product name detected. All product names must be unique.", error);
                                    } else {
                                        log.error("Error saving products: ", error);
                                    }
                                })
                                .then();
                    } else {
                        log.info("Database already contains {} products. Skipping initialization.", count);
                        return Flux.empty().then();
                    }
                })
                .subscribe(
                        null,
                        error -> log.error("Error initializing data: ", error),
                        () -> log.info("Data initialization completed. All products have unique names.")
                );
    }

    private List<Product> generateProducts() {
        String[] categories = {
                "Electronics", "Clothing", "Home & Kitchen", "Sports & Outdoors",
                "Books", "Toys & Games", "Beauty & Personal Care", "Automotive",
                "Health & Household", "Grocery"
        };

        String[] brands = {
                "TechCorp", "FashionBrand", "HomeStyle", "SportPro", "BookWorld",
                "ToyLand", "BeautyPlus", "AutoMax", "HealthFirst", "FreshMarket"
        };

        List<Product> products = new java.util.ArrayList<>();

        for (int i = 1; i <= 100; i++) {
            String category = categories[i % categories.length];
            String brand = brands[i % brands.length];
            String name = generateProductName(category, i);
            String description = String.format("High-quality %s product from %s. Perfect for everyday use.", category.toLowerCase(), brand);
            BigDecimal price = BigDecimal.valueOf(9.99 + (i * 2.5)).setScale(2, java.math.RoundingMode.HALF_UP);
            Integer stock = 50 + (i % 100);

            products.add(new Product(
                    null,
                    name,
                    category,
                    description,
                    price,
                    stock,
                    brand
            ));
        }

        return products;
    }

    private String generateProductName(String category, int index) {
        String baseName = switch (category) {
            case "Electronics" -> "Smart Device";
            case "Clothing" -> "Fashion Item";
            case "Home & Kitchen" -> "Home Essential";
            case "Sports & Outdoors" -> "Sports Gear";
            case "Books" -> "Book Collection";
            case "Toys & Games" -> "Toy Set";
            case "Beauty & Personal Care" -> "Beauty Product";
            case "Automotive" -> "Auto Accessory";
            case "Health & Household" -> "Health Product";
            case "Grocery" -> "Food Item";
            default -> "Product";
        };
        return baseName + " " + index;
    }
}

