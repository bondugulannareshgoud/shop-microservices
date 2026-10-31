# Production Concepts Covered

This project is intentionally designed to cover the concepts commonly used in real Spring Boot microservice applications.

## 1. Spring Boot
- Configuration
- Profiles
- Dependency injection
- REST APIs
- Actuator
- Clean package structure

## 2. Spring Data JPA
- Entity mapping
- Repository
- Relationships
- Transactions
- Pagination and sorting
- Optimistic locking
- Auditing
- N+1 awareness

## 3. Validation
- @Valid
- @NotBlank
- @Email
- @Positive
- @NotNull
- Custom validation when needed

## 4. Exception Handling
- @RestControllerAdvice
- Standard error response
- Validation error mapping
- Business exceptions
- 404 / 400 / 409 / 401 / 403 / 500

## 5. Spring Security
- Authentication
- Authorization
- BCrypt
- JWT
- Role-based access
- Stateless security
- Security filter chain
- Method security

## 6. Microservices
- Independent services
- Database-per-service
- Service boundaries
- Synchronous communication
- Service discovery

## 7. Eureka
- Service registration
- Service discovery
- Load-balanced service lookup

## 8. API Gateway
- Single entry point
- Routing
- Authentication at edge
- Global filters
- Correlation ID
- Rate limiting concepts

## 9. OpenFeign
- Service-to-service REST communication
- Declarative HTTP client
- Error handling
- Timeout configuration

## 10. Resilience4j
This project will explicitly demonstrate:
- Circuit Breaker
- Retry
- Time Limiter
- Bulkhead
- Rate Limiter
- Fallback methods

Example:

Order Service
  -> Product Service
       -> timeout/failure
       -> Retry
       -> Circuit Breaker
       -> Fallback response

The goal is to understand not only annotations, but WHY resilience patterns are needed.

## 11. Distributed Systems Concepts
- Partial failure
- Timeout
- Retry storm
- Circuit breaking
- Idempotency
- Eventual consistency
- Service availability
- Synchronous vs asynchronous communication

## 12. Kafka / Event-Driven Architecture
A later module will demonstrate:
- Producer
- Consumer
- Topics
- Consumer groups
- Event-based order processing
- Eventual consistency

Example:

Order Created
   -> Kafka event
   -> Inventory Consumer
   -> Notification Consumer

## 13. Observability
- Spring Boot Actuator
- Health checks
- Metrics
- Structured logging
- Correlation/request ID
- Distributed tracing concepts
- Micrometer
- Prometheus/Grafana concepts

## 14. Caching
A later module will demonstrate:
- Redis
- @Cacheable
- @CacheEvict
- Cache-aside pattern
- TTL
- Cache invalidation

Example:

Product request
   -> Redis
   -> cache hit = return immediately
   -> cache miss = DB -> Redis -> response

## 15. Database Production Concepts
- Database per service
- Transactions
- Indexes
- Pagination
- Optimistic locking
- Auditing
- Flyway migrations

## 16. API Design
- Request/Response DTOs
- Versioning
- Consistent HTTP status codes
- Idempotency
- Pagination
- Error contract

## 17. Configuration
- application.yml
- Profiles
- Environment variables
- Config Server
- Secrets should not be committed

## 18. Testing
- JUnit 5
- Mockito
- Unit tests
- Controller tests
- Repository tests
- Integration tests
- Testcontainers

## 19. Docker
- Dockerfile
- Docker Compose
- MySQL containers
- Service containers
- Environment configuration

## 20. CI/CD Concepts
A final module will explain:
- Git
- Maven build
- Test stage
- Docker image
- Deployment pipeline
- Environment separation

# Final Architecture

                         Client
                           |
                           v
                    +-------------+
                    | API Gateway |
                    |    :8080    |
                    +-------------+
                           |
                    JWT / Filters
                           |
             +-------------+-------------+
             |             |             |
             v             v             v
        User Service  Product Service  Order Service
           :8081         :8082           :8083
             |             |               |
           userdb       productdb        orderdb
                                           |
                                      OpenFeign
                                       /                                            /                                             v          v
                                  User       Product

                    +-----------------------+
                    |    Eureka Server      |
                    |        :8761          |
                    +-----------------------+

                    +-----------------------+
                    |    Config Server      |
                    |        :8888          |
                    +-----------------------+

Later:
                    +-----------------------+
                    |       Redis           |
                    +-----------------------+

                    +-----------------------+
                    |       Kafka           |
                    +-----------------------+

                    +-----------------------+
                    | Prometheus + Grafana  |
                    +-----------------------+
