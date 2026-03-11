# Banking Microservices Application

A production-ready **MVP Banking Application** built with **Java 17**, **Spring Boot 3.2**, and **Spring Cloud 2023**.  
Implements the full microservices pattern: service discovery, centralised configuration, API gateway, and inter-service communication.

---

## Architecture Overview

```
                        ┌─────────────────┐
                        │   API Gateway   │  :8080
                        │ (Spring Cloud   │
                        │   Gateway)      │
                        └────────┬────────┘
                                 │  routes
               ┌─────────────────┼─────────────────┐
               │                                   │
    ┌──────────▼──────────┐           ┌────────────▼────────────┐
    │  Customer Service   │◄──Feign───►  Account Service        │
    │  :8081              │           │  :8082                  │
    │  (H2 in-memory DB)  │           │  (H2 in-memory DB)      │
    └─────────────────────┘           └─────────────────────────┘
               │                                   │
               └─────────────┬─────────────────────┘
                             │  register / discover
                    ┌────────▼────────┐
                    │  Eureka Server  │  :8761
                    └────────┬────────┘
                             │
                    ┌────────▼────────┐
                    │  Config Server  │  :8888
                    └─────────────────┘
```

---

## Services

| Service          | Port | Description                                    |
|------------------|------|------------------------------------------------|
| eureka-server    | 8761 | Netflix Eureka service discovery               |
| config-server    | 8888 | Spring Cloud Config (native filesystem)        |
| api-gateway      | 8080 | Spring Cloud Gateway — single entry point      |
| customer-service | 8081 | Customer CRUD + cascade delete to accounts     |
| account-service  | 8082 | Account operations with customer validation    |

---

## Prerequisites

- **Java 17+**
- **Maven 3.8+**

---

## Startup Order (IMPORTANT)

Services must be started in this exact order:

```
1. eureka-server
2. config-server
3. api-gateway
4. customer-service
5. account-service
```

---

## How to Run Each Service

```bash
# From each service directory:
mvn spring-boot:run

# Or build and run the JAR:
mvn clean package -DskipTests
java -jar target/<service-name>-1.0.0.jar
```

### Quick Start (5 separate terminals)

```bash
cd eureka-server    && mvn spring-boot:run &
cd config-server    && mvn spring-boot:run &
cd api-gateway      && mvn spring-boot:run &
cd customer-service && mvn spring-boot:run &
cd account-service  && mvn spring-boot:run &
```

---

## API Reference

All requests go through the **API Gateway on port 8080**.

### Customer Service APIs

#### 1. Add Customer
```http
POST http://localhost:8080/api/customers
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phone": "+1-555-0100",
  "address": "123 Main Street, New York, NY 10001"
}
```

#### 2. Get All Customers
```http
GET http://localhost:8080/api/customers
```

#### 3. Get Single Customer
```http
GET http://localhost:8080/api/customers/{id}
```

#### 4. Update Customer
```http
PUT http://localhost:8080/api/customers/{id}
Content-Type: application/json

{
  "firstName": "Jane",
  "lastName": "Doe",
  "email": "jane.doe@example.com",
  "phone": "+1-555-0200",
  "address": "456 Oak Avenue, Chicago, IL 60601"
}
```

#### 5. Delete Customer
```http
DELETE http://localhost:8080/api/customers/{id}
```
> ⚠️ Deleting a customer automatically cascades to delete all associated accounts via Feign client.

---

### Account Service APIs

#### 1. Create Account
```http
POST http://localhost:8080/api/accounts
Content-Type: application/json

{
  "customerId": 1,
  "accountType": "SAVINGS",
  "initialBalance": 1000.00
}
```
> `accountType` can be `SAVINGS` or `CURRENT`

#### 2. Deposit Money
```http
POST http://localhost:8080/api/accounts/{accountId}/deposit
Content-Type: application/json

{
  "customerId": 1,
  "amount": 500.00
}
```
> ✅ Customer is validated against Customer Service before the deposit is processed.

#### 3. Withdraw Money
```http
POST http://localhost:8080/api/accounts/{accountId}/withdraw
Content-Type: application/json

{
  "customerId": 1,
  "amount": 200.00
}
```
> ✅ Customer is validated + insufficient funds check is performed.

#### 4. Get Account Details
```http
GET http://localhost:8080/api/accounts/{accountId}
```
> Returns account details **enriched** with full customer information from Customer Service.

#### 5. Delete Account
```http
DELETE http://localhost:8080/api/accounts/{accountId}
```

---

## Error Responses

All errors return a consistent JSON structure:

```json
{
  "status": 404,
  "error": "Customer Not Found",
  "message": "Customer not found with id: 99",
  "path": "/api/customers/99",
  "timestamp": "2024-03-15 10:30:00",
  "validationErrors": null
}
```

### HTTP Status Codes

| Status | Meaning                                            |
|--------|----------------------------------------------------|
| 201    | Resource created successfully                      |
| 200    | OK                                                 |
| 204    | Deleted successfully (no content)                  |
| 400    | Bad request / validation error / insufficient funds|
| 404    | Customer or Account not found                      |
| 409    | Duplicate customer email                           |
| 422    | Invalid customer reference in transaction          |
| 500    | Internal server error                              |

---

## H2 Console (Development)

Access the in-memory databases during development:

- **Customer DB**: http://localhost:8081/h2-console  
  JDBC URL: `jdbc:h2:mem:customerdb`

- **Account DB**: http://localhost:8082/h2-console  
  JDBC URL: `jdbc:h2:mem:accountdb`

Username: `sa` | Password: `password`

---

## Service Discovery

View all registered services at: http://localhost:8761

---

## Config Server

View a service's resolved configuration:
```
http://localhost:8888/customer-service/default
http://localhost:8888/account-service/default
http://localhost:8888/api-gateway/default
```

---

## Cross-Cutting Concerns Implemented

| Concern                        | Implementation                                                  |
|--------------------------------|-----------------------------------------------------------------|
| **Exception Handling**         | `@RestControllerAdvice` GlobalExceptionHandler in each service  |
| **Centralised Config**         | Spring Cloud Config Server with native filesystem profiles      |
| **Service Discovery**          | Netflix Eureka Server + Eureka Clients                          |
| **API Gateway**                | Spring Cloud Gateway with load-balanced routes                  |
| **Inter-service Communication**| OpenFeign clients with fallback implementations                 |
| **Input Validation**           | `@Valid` + Bean Validation (Jakarta) on all request DTOs        |
| **Logging**                    | SLF4J with DEBUG-level tracing for all business operations      |
| **Transaction Management**     | `@Transactional` on all service methods                         |

---

## Project Structure

```
banking-microservices/
├── eureka-server/           # Service registry
├── config-server/           # Centralised configuration
│   └── src/main/resources/config/
│       ├── customer-service.yml
│       ├── account-service.yml
│       └── api-gateway.yml
├── api-gateway/             # Single entry point
├── customer-service/        # Customer CRUD
│   └── src/main/java/com/banking/customer/
│       ├── controller/      # REST endpoints
│       ├── service/         # Business logic
│       ├── repository/      # JPA data access
│       ├── entity/          # JPA entities
│       ├── dto/             # Request/Response DTOs
│       ├── exception/       # Custom exceptions + global handler
│       └── client/          # Feign client → Account Service
└── account-service/         # Account operations
    └── src/main/java/com/banking/account/
        ├── controller/      # REST endpoints
        ├── service/         # Business logic
        ├── repository/      # JPA data access
        ├── entity/          # JPA entities
        ├── dto/             # Request/Response DTOs
        ├── exception/       # Custom exceptions + global handler
        └── client/          # Feign client → Customer Service
```
