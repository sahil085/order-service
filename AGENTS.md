# AGENTS.md

## Architecture Overview
- **Microservice**: Spring Boot REST API for eCommerce order/cart management
- **Data Flow**: Controllers → Services → Repositories → MySQL (JPA/Hibernate)
- **Security**: Role-based access via headers (`X-User`, `X-Role`) - only `ROLE_CUSTOMER` can manage orders/carts
- **Tracing**: Correlation ID (`X-Correlation-Id`) in logs/responses via MDC
- **Entities**: Extend `BaseEntity` for JPA auditing (`createdBy`, `createdDate`, etc.)

## Key Patterns
- **Lombok Usage**: Entities/DTOs use `@Builder`, `@Getter/@Setter`, `@NoArgsConstructor/@AllArgsConstructor`
- **Response Format**: All endpoints return `ApiResponse<T>` with correlation ID via `ApiResponseBuilder.success()`
- **User Context**: ThreadLocal-based `UserContext` for request-scoped user/role data
- **Validation**: Jakarta validation on DTOs (e.g., `@NotNull`, `@Min(1)`)
- **Logging**: Structured with `@Slf4j`, includes correlation ID, user, operation details
- **Transactions**: `@Transactional` on service classes
- **Authorization**: Services check `UserContext.getRole()` before operations

## Developer Workflows
- **Build/Run**: `./mvnw.cmd spring-boot:run` (port 8082, MySQL auto-DDL update)
- **Test**: `./mvnw.cmd test` (JUnit with Spring Boot test starter)
- **Debug**: Standard Spring Boot debug (add `--debug` or JDWP in IDE)
- **Database**: Local MySQL `ecommerce` (root/admin), `show-sql: true`
- **Production**: Use `application-prod.yml` profile, Docker build with `docker build -t orderservice .`, run with env vars for DB

## Production Readiness
- **Monitoring**: Spring Boot Actuator endpoints (`/actuator/health`, `/actuator/metrics`, `/actuator/prometheus`)
- **Containerization**: Dockerfile with health checks
- **Configuration**: Environment-specific configs (dev/prod), externalized DB credentials
- **Security**: Role-based auth via headers, assume API gateway for JWT/OAuth
- **Error Handling**: Custom exceptions with consistent API responses
- **Logging**: Structured logs with correlation IDs, file logging in prod
- **Database**: Connection pooling (HikariCP), DDL validate in prod

## Conventions
- **Package Structure**: `controller/service/repository/entity/dto/enums/exception/common/config/filter/util`
- **Naming**: REST paths lowercase (`/orders`, `/cart`), entities snake_case tables (`orders`, `cart_items`)
- **Enums**: String-based (e.g., `OrderStatus.PENDING`)
- **DTOs**: Inner static classes for nested objects (e.g., `CartRequest.Item`)
- **Exceptions**: Custom runtime exceptions with `@RestControllerAdvice` handlers

## Examples
- **Entity Builder**: `Order.builder().userEmail(user).status(OrderStatus.PENDING).build()`
- **Service Logging**: `log.info("START createOrder | user={} | correlationId={}", user, MDC.get("correlationId"))`
- **Auth Check**: `if (!"ROLE_CUSTOMER".equals(UserContext.getRole())) throw new UnauthorizedActionException()`
- **Repository Query**: `cartRepo.findByUserEmail(user).orElseGet(() -> createCart(user))`
