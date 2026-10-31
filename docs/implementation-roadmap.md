# Implementation Roadmap

## Phase 1 — Spring Boot + JPA
Build User Service completely:
- Entity
- Repository
- DTO
- Service
- Controller
- Validation
- Global exception handler
- MySQL

## Phase 2 — Product Service
Repeat the same clean structure.

## Phase 3 — Order Service
Add:
- Order entity
- Repository
- DTOs
- Service
- Controller
- Feign clients

## Phase 4 — Microservice communication
Order Service -> User Service
Order Service -> Product Service

## Phase 5 — Eureka
Services register themselves and communicate by service name.

## Phase 6 — Gateway
Client calls only port 8080.

## Phase 7 — Security
- Register
- Login
- BCrypt password hashing
- JWT generation
- JWT validation
- Role authorization
- Gateway security

## Phase 8 — Production hardening
- exception response standard
- logging
- actuator
- request correlation ID
- timeouts
- configuration separation
- Docker
- environment variables
