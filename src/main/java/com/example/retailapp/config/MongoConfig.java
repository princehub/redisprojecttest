package com.example.retailapp.config;

import com.example.retailapp.model.Product;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.data.mongodb.core.index.ReactiveIndexOperations;

@Configuration
@Slf4j
public class MongoConfig {

    private final ReactiveMongoTemplate mongoTemplate;

    public MongoConfig(ReactiveMongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void createIndexes() {
        ReactiveIndexOperations indexOps = mongoTemplate.indexOps(Product.class);
        
        Index indexDefinition = new Index().on("name", org.springframework.data.domain.Sort.Direction.ASC)
                .unique()
                .named("unique_product_name");
        
        indexOps.ensureIndex(indexDefinition).subscribe(
                index -> log.info("Created unique index on product name field"),
                error -> log.error("Error creating unique index on product name: ", error)
        );
    }
}

