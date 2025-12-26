# Spring Boot Reactive Application with Redis and MongoDB

This is a Spring Boot reactive application that demonstrates Redis caching with MongoDB as the primary data store.

## Features

- Spring Boot 3.2.0 with WebFlux (Reactive)
- MongoDB Reactive for data persistence
- Redis Reactive for caching
- 100 retail products pre-loaded in MongoDB
- Two cached service methods:
  - Get products by name
  - Get products by category
- Cache TTL: 60 minutes
- REST API endpoints for testing

## Prerequisites

- Java 21
- Docker and Docker Compose
- Gradle (or use the provided wrapper)

## Getting Started

### 1. Start MongoDB and Redis using Docker Compose

```bash
docker-compose up -d
```

This will start:
- MongoDB on port 27017
- Redis on port 6379

### 2. Build the application

```bash
./gradlew build
```

### 3. Run the application

```bash
./gradlew bootRun
```

The application will start on port 8080 and automatically initialize 100 retail products in MongoDB.

## API Endpoints

### Get Products by Name
```
GET http://localhost:8080/api/products/name/{name}
http://localhost:8080/api/products/name/Electronics
```

Example:
```bash
curl http://localhost:8080/api/products/name/Smart
```

### Get Products by Category
```
GET http://localhost:8080/api/products/category/{category}
```

Example:
```bash
curl http://localhost:8080/api/products/category/Electronics
```

## Testing Cache Behavior

1. **First call**: The request will hit MongoDB and store the result in Redis cache
   - Check logs for: "Fetching products by name/category from MongoDB"

2. **Subsequent calls (within 60 minutes)**: The request will be served from Redis cache
   - No MongoDB query will be executed
   - Response will be faster

3. **After 60 minutes**: Cache expires and the next request will fetch from MongoDB again

## Project Structure

```
.
├── src/
│   ├── main/
│   │   ├── java/com/example/retailapp/
│   │   │   ├── RetailApplication.java       # Main application class
│   │   │   ├── config/
│   │   │   │   ├── DataInitializer.java     # Initializes 100 products
│   │   │   │   └── RedisConfig.java         # Redis cache configuration
│   │   │   ├── controller/
│   │   │   │   └── ProductController.java   # REST API endpoints
│   │   │   ├── model/
│   │   │   │   └── Product.java             # Product entity
│   │   │   ├── repository/
│   │   │   │   └── ProductRepository.java   # MongoDB repository
│   │   │   └── service/
│   │   │       ├── CacheService.java         # Redis cache service
│   │   │       └── ProductService.java       # Service with caching
│   │   └── resources/
│   │       └── application.yml              # Application configuration
├── build.gradle                              # Gradle build file
├── docker-compose.yml                        # Docker Compose configuration
└── gradlew                                   # Gradle wrapper script
```

## Cache Configuration

- Cache names: `productsByName` and `productsByCategory`
- TTL: 60 minutes (3600000 milliseconds)
- Cache keys: Product name or category (case-insensitive)

## Stopping Services

To stop MongoDB and Redis:

```bash
docker-compose down
```

To stop and remove volumes:

```bash
docker-compose down -v
```

## Notes

- The application uses reactive programming with Project Reactor
- Redis caching is implemented using a reactive cache service (`CacheService`) that manually handles Redis operations
- Note: Spring's `@Cacheable` annotation doesn't work well with reactive types (Flux/Mono), so manual caching is used
- First-time requests will be slower as they fetch from MongoDB
- Subsequent requests within the cache TTL (60 minutes) will be served from Redis
- Cache keys are automatically generated based on the search parameter (name or category)

