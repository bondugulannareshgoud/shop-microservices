# SHOP MICROSERVICES

> A Spring Boot-based e-commerce microservices project demonstrating service decomposition, service discovery, centralized configuration, API Gateway security, inter-service communication, resilience, and database-per-service design.

---

## 1. PROJECT OVERVIEW

This project is built to demonstrate how an e-commerce application can be divided into independently deployable services. Each service owns its business responsibility and data, while the API Gateway provides a single entry point for client requests.

## 2. PROJECT MODULES

| Module | Responsibility |
|---|---|
| `discovery-server` | Eureka Service Registry |
| `config-server` | Centralized configuration server |
| `api-gateway` | Single entry point, routing, JWT authentication and RBAC |
| `user-service` | User registration, lookup and authentication-related APIs |
| `product-service` | Product management and stock operations |
| `order-service` | Order creation and order retrieval |

## 3. TECHNOLOGY STACK

| Category | Technologies |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.0.0, Spring Cloud 2025.1.0 |
| Build | Maven |
| Web | Spring Web, Spring WebFlux (Gateway) |
| Persistence | Spring Data JPA, Hibernate, MySQL |
| Service discovery | Spring Cloud Netflix Eureka |
| Configuration | Spring Cloud Config |
| Gateway | Spring Cloud Gateway |
| Service communication | Spring Cloud OpenFeign |
| Security | Spring Security, JWT resource-server support |
| Resilience | Resilience4j Retry and Circuit Breaker |
| Monitoring | Spring Boot Actuator |
| Utilities | Lombok, Jakarta Bean Validation, MDC-based request logging |

## 4. SERVICE PORTS

| Service | Port |
|---|---:|
| Eureka Discovery Server | `8761` |
| Config Server | `8888` |
| API Gateway | `8080` |
| User Service | `8081` |
| Product Service | `8082` |
| Order Service | `8083` |

The API Gateway is the client-facing entry point. Backend services register with Eureka and obtain centralized configuration from Config Server.

## 5. DATABASE DESIGN

This project follows the **database-per-service** pattern.

| Service | Database |
|---|---|
| User Service | `userdb` |
| Product Service | `productdb` |
| Order Service | `orderdb` |

Each service owns its data. Other services access that data through service APIs, not by directly querying another service's database.

## 6. HIGH-LEVEL ARCHITECTURE

```text
                         CLIENT
                           |
                           v
                  API GATEWAY :8080
                 - Route matching
                 - JWT authentication
                 - Role-based authorization
                 - Request tracking headers
                           |
             +-------------+-------------+
             |             |             |
             v             v             v
        USER SERVICE  PRODUCT SERVICE  ORDER SERVICE
           :8081          :8082          :8083
                                           |
                                    OpenFeign calls
                                      /       \
                                     v         v
                              USER SERVICE  PRODUCT SERVICE

        EUREKA :8761       CONFIG SERVER :8888
        Service discovery  Centralized configuration
```

Eureka helps services discover one another. Config Server supplies centralized configuration. Order Service validates the user and product, calculates the order amount, requests stock reduction, and persists the order.

## 7. MODULE RESPONSIBILITIES AND IMPORTANT ANNOTATIONS

### 7.1 DISCOVERY SERVER

**Purpose**
- Runs the Eureka registry.
- Allows backend services to register and discover other services.

**Important annotations**
- `@SpringBootApplication` — Marks the Spring Boot application entry point.
- `@EnableEurekaServer` — Enables the Eureka Server registry.

**Typical configuration**
- Eureka server port: `8761`.
- Client services register with the discovery server.
- Eureka client health-check integration is enabled in the services.

### 7.2 CONFIG SERVER

**Purpose**
- Provides centralized application configuration to the microservices.
- Uses the project's `config-repo` directory as the native configuration source.

**Important annotations**
- `@SpringBootApplication` — Marks the Spring Boot application entry point.
- `@EnableConfigServer` — Enables Spring Cloud Config Server functionality.

**Typical configuration**
- Config Server port: `8888`.
- Native search location: `file:./config-repo`.
- Actuator health/info endpoints are exposed for monitoring.

### 7.3 API GATEWAY

**Purpose**
- Provides one entry point for client requests.
- Routes requests to User, Product, and Order services.
- Validates JWT access tokens.
- Applies role-based access control.
- Generates request-tracking headers.

**Important annotations and configuration**
- `@SpringBootApplication` — Gateway application entry point.
- `@Configuration` — Declares a configuration class.
- `@Bean` — Registers configured objects such as the reactive security filter chain.
- `SecurityWebFilterChain` — Configures reactive Spring Security for the WebFlux-based Gateway.

**Security behavior**
- CSRF is disabled for this stateless API configuration.
- User registration and login endpoints are public.
- Actuator health is public.
- Product read access is allowed to USER and ADMIN roles.
- Product write operations (POST, PUT, DELETE, PATCH) require ADMIN.
- JWT resource-server support validates bearer tokens.

**Gateway routes**
- `/api/users/**` -> User Service
- `/api/products/**` -> Product Service
- `/api/orders/**` -> Order Service

> **Note:** The Gateway is reactive (WebFlux). Do not use servlet `OncePerRequestFilter` in the Gateway. Its security configuration uses `SecurityWebFilterChain`.

### 7.4 USER SERVICE

**Purpose**
- Handles user registration and user lookup.
- Validates incoming registration data.
- Prevents duplicate email registration.
- Returns response DTOs without exposing the password.

**Important annotations**
- `@SpringBootApplication` — Application entry point.
- `@RestController` — Declares REST controller classes.
- `@RequestMapping` — Defines a controller's base URL.
- `@PostMapping` — Maps HTTP POST endpoints.
- `@GetMapping` — Maps HTTP GET endpoints.
- `@RequestBody` — Binds JSON request content to a Java object.
- `@PathVariable` — Binds values from the URL path.
- `@Valid` — Triggers validation on request DTOs.
- `@NotBlank` — Rejects null, empty, or whitespace-only text.
- `@Email` — Validates email format.
- `@Size` — Enforces a configured size range, such as the password minimum length.
- `@Entity` — Marks a JPA entity.
- `@Id` — Marks the primary key.
- `@GeneratedValue` — Configures primary-key generation.
- `@Repository` — Marks the persistence repository component (Spring Data repositories may also be discovered automatically through repository scanning).
- `@Service` — Marks the business service component.
- `@RestControllerAdvice` — Centralizes REST exception handling.
- `@ExceptionHandler` — Maps specific exception types to handler methods.
- Lombok annotations used in DTOs/classes include `@Data`, `@Builder`, `@AllArgsConstructor`, `@NoArgsConstructor`, and `@RequiredArgsConstructor` where present in the respective classes.

**Validation examples**
- Name: `@NotBlank`
- Email: `@NotBlank` and `@Email`
- Password: `@Size(min = 8)`

**Error response**

User Service returns the shared error response shape:

`timestamp`, `status`, `error`, `messages`, `path`.

### 7.5 PRODUCT SERVICE

**Purpose**
- Creates and retrieves products.
- Supports listing products with pagination.
- Supports product update and deletion.
- Supports stock reduction and stock restoration.
- Provides a versioned product response contract.

**Important annotations**
- `@SpringBootApplication` — Application entry point.
- `@RestController` — Declares REST controller classes.
- `@RequestMapping` — Defines the base endpoint path.
- `@PostMapping`, `@GetMapping`, `@PutMapping`, `@DeleteMapping`, `@PatchMapping` — Map controller methods to HTTP operations.
- `@RequestBody` — Binds JSON request content.
- `@PathVariable` — Binds path values such as product ID.
- `@RequestParam` — Binds query parameters, for example pagination parameters.
- `@Valid` — Triggers DTO validation.
- `@NotBlank` — Validates required text fields such as product name and description.
- `@Entity`, `@Table`, `@Id`, `@GeneratedValue` — Map the product entity to its database table and primary key.
- `@Service` — Marks the product business service.
- `@Repository` — Marks the persistence layer where explicitly used.
- `@RestControllerAdvice` and `@ExceptionHandler` — Provide centralized error handling.
- Lombok annotations such as `@Data`, `@Builder`, `@AllArgsConstructor`, and `@NoArgsConstructor` are used in DTOs/entities where present.

**Product API versioning**
- V1 and V2 response contracts demonstrate how an API can evolve without changing the underlying product entity.
- V2 includes an availability value derived from stock.

**Stock operations**
- Stock reduction checks whether enough stock is available.
- Stock restoration adds the requested quantity back.

**Error response**

Product Service returns the shared error response shape:

`timestamp`, `status`, `error`, `messages`, `path`.

### 7.6 ORDER SERVICE

**Purpose**
- Creates orders and retrieves orders.
- Validates user and product information through Feign clients.
- Calculates order totals using product price and quantity.
- Reduces product stock during order creation.
- Attempts stock compensation if persistence/processing fails.
- Supports an idempotency key to avoid sequential duplicate order creation.
- Uses order status values such as `PENDING`, `CREATED`, `CONFIRMED`, and `CANCELLED` as defined in the project enum.

**Important annotations**
- `@SpringBootApplication` — Application entry point.
- `@RestController` — Declares REST controller classes.
- `@RequestMapping` — Defines the controller base path.
- `@PostMapping` and `@GetMapping` — Map create and read endpoints.
- `@RequestBody` — Binds JSON request data.
- `@RequestHeader` — Reads the `Idempotency-Key` header.
- `@PathVariable` — Binds order ID or user ID from the URL.
- `@Valid` — Triggers request DTO validation.
- `@NotNull` and `@Positive` — Validate required numeric values and positive quantities where used.
- `@Entity`, `@Table`, `@Id`, `@GeneratedValue` — Map order data to the database.
- `@Column` — Configures entity column behavior, including the unique idempotency key.
- `@Version` — Enables JPA optimistic locking through a version field.
- `@Lock` — Configures a repository query lock where used.
- `@Query` — Declares a custom repository query where used.
- `@Param` — Binds method parameters to named query parameters.
- `@Service` — Marks the order business service.
- `@RestControllerAdvice` and `@ExceptionHandler` — Handle validation, business, Feign, downstream availability, and unexpected exceptions.
- `@FeignClient` — Declares declarative HTTP clients for other services.
- `@Configuration` and `@Bean` — Register configuration objects such as Feign interceptors where used.
- `@Slf4j` — Provides an SLF4J logger through Lombok.

**Inter-service calls**
- Order Service -> User Service: validate/fetch user details.
- Order Service -> Product Service: fetch product details and update stock.

**Idempotency**
- The `Idempotency-Key` request header identifies a client operation.
- The key is stored with a unique database constraint.
- A repeated sequential request with the same key returns the existing order.
- This implementation demonstrates basic idempotency; it should not be described as a complete distributed exactly-once guarantee.

**Error response**

Order Service returns the shared error response shape:

`timestamp`, `status`, `error`, `messages`, `path`.

## 8. INTER-SERVICE COMMUNICATION

Spring Cloud OpenFeign is used by Order Service to call User Service and Product Service using declarative HTTP clients.

Eureka service discovery allows services to resolve registered service instances. The Gateway routes incoming API traffic to backend services.

## 9. RESILIENCE

Resilience4j is used for basic Retry and Circuit Breaker behavior around Product Service communication.

- **Retry:** Retries configured calls after eligible failures.
- **Circuit Breaker:** Prevents repeated calls when the configured failure threshold is reached and the circuit is open.

## 10. SECURITY

- JWT bearer-token authentication is configured at the API Gateway.
- Role-based authorization is applied to product operations.
- Public registration/login and health endpoints are configured separately.
- Passwords are not included in User Service response DTOs.

## 11. LOGGING AND REQUEST TRACKING

The project uses the following request-tracking headers and mechanisms:

- `X-Correlation-ID`
- `X-Transaction-ID`
- `X-Request-ID`
- MDC (Mapped Diagnostic Context) in servlet-based services.
- A Feign `RequestInterceptor` to forward tracking headers to downstream services.
- Log patterns that include the tracking IDs.

The Gateway is reactive and uses a reactive filter for request IDs. The backend MVC services use servlet filters to populate MDC.

## 12. HEALTH CHECKS

Spring Boot Actuator is configured in the services.

**Exposed endpoints**
- `/actuator/health`
- `/actuator/info`

Eureka health-check integration is enabled in the client services.

## 13. API ENDPOINTS

**Base paths confirmed in the project**
- User Service: `/api/users`
- Product Service: `/api/products`
- Order Service: `/api/orders`

**Order endpoints**
- `POST /api/orders`
- `GET /api/orders/{id}`
- `GET /api/orders`
- `GET /api/orders/user/{userId}`

Product Service includes create, get-by-ID, get-all (with pagination), update, delete, stock-reduction, and stock-restoration operations.

User Service includes registration and user lookup operations.

For the exact endpoint list and HTTP methods, refer to the controller classes in each module because endpoint methods may evolve during development.

## 14. RUNNING THE PROJECT

**Prerequisites**
- Java 21
- Maven
- Docker
- MySQL (or the project's Docker-based MySQL setup)

**Recommended startup order**
1. Start MySQL containers/databases.
2. Start Config Server.
3. Start Eureka Discovery Server.
4. Start User Service.
5. Start Product Service.
6. Start Order Service.
7. Start API Gateway.

**Verify**
- Eureka dashboard: `http://localhost:8761`
- Config Server: `http://localhost:8888`
- Gateway: `http://localhost:8080`
- Actuator health: `http://localhost:8081/actuator/health` (use the relevant service port for each service)

Use the API Gateway URL for client-facing API requests.

## 15. PROJECT DESIGN CONCEPTS DEMONSTRATED

- Microservice decomposition
- Database per service
- Service discovery with Eureka
- Centralized configuration
- API Gateway routing
- JWT authentication and RBAC
- REST API design and DTO mapping
- Bean Validation
- Centralized exception response structure
- OpenFeign service-to-service communication
- Resilience4j Retry and Circuit Breaker
- Stock management and compensation
- Basic idempotency
- Optimistic locking
- API versioning
- Pagination
- Actuator health checks
- Correlation/transaction/request ID logging

---

![img.png](img.png)
