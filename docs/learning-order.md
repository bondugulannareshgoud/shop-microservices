# Recommended Learning Order

Do not learn all technologies simultaneously.

## Phase 1
Spring Boot
  -> REST
  -> DTO
  -> Validation
  -> Exception handling

## Phase 2
Spring Data JPA
  -> Entity
  -> Repository
  -> Transactions
  -> Pagination
  -> Auditing

## Phase 3
User Service
  -> Register
  -> Login
  -> BCrypt
  -> JWT

## Phase 4
Product Service
  -> CRUD
  -> validation
  -> pagination

## Phase 5
Order Service
  -> order creation
  -> transaction
  -> database

## Phase 6
Microservice communication
  -> OpenFeign
  -> Eureka

## Phase 7
Resilience
  -> timeout
  -> retry
  -> circuit breaker
  -> bulkhead
  -> fallback

## Phase 8
API Gateway
  -> routing
  -> JWT validation
  -> filters
  -> rate limiting concepts

## Phase 9
Redis
  -> caching
  -> TTL
  -> cache invalidation

## Phase 10
Kafka
  -> events
  -> consumers
  -> eventual consistency

## Phase 11
Observability
  -> Actuator
  -> metrics
  -> logs
  -> tracing

## Phase 12
Testing
  -> unit
  -> integration
  -> Testcontainers

## Phase 13
Docker + CI/CD
  -> containerization
  -> build
  -> deployment concepts

At the end, the application should be explainable from request entry to database/event/response.
