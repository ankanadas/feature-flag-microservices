# Design Document: Feature Flag Microservices Demo

## Overview

This system demonstrates enterprise feature flag capabilities using three Spring Boot microservices. The architecture showcases LaunchDarkly integration for gradual rollout, enabling features for a percentage of users without redeployment. The system implements two feature-flagged capabilities: enhanced product display and express checkout.

### Technology Stack

- **Framework**: Spring Boot 3.x with Java 17+
- **Feature Flags**: LaunchDarkly Java SDK
- **Communication**: REST APIs with RestTemplate/WebClient
- **Data Storage**: In-memory (H2) for demonstration purposes
- **Build Tool**: Maven
- **API Documentation**: SpringDoc OpenAPI (Swagger)

### Why LaunchDarkly

LaunchDarkly is recommended as the most widely adopted enterprise feature flag solution, offering:
- Robust percentage-based rollout capabilities
- Real-time flag updates without service restart
- User targeting and segmentation
- Comprehensive SDKs for Java/Spring Boot
- Dashboard for non-technical stakeholders

## Architecture

### System Architecture

```mermaid
graph TB
    Client[Client/Demo Script]
    LD[LaunchDarkly Service]
    
    subgraph Microservices
        US[User Service :8081]
        PS[Product Service :8082]
        OS[Order Service :8083]
    end
    
    Client -->|REST API| US
    Client -->|REST API| PS
    Client -->|REST API| OS
    
    OS -->|Get User| US
    OS -->|Get Product| PS
    
    US -.->|Evaluate Flags| LD
    PS -.->|Evaluate Flags| LD
    OS -.->|Evaluate Flags| LD
```

### Service Responsibilities

**User Service (Port 8081)**
- Manages user profiles and metadata
- Provides user lookup for other services
- Evaluates user-specific feature flags
- Endpoints: GET /users/{id}, POST /users, GET /users

**Product Service (Port 8082)**
- Manages product catalog
- Implements enhanced-product-display feature flag
- Returns different product detail levels based on flag state
- Endpoints: GET /products/{id}, GET /products

**Order Service (Port 8083)**
- Processes order creation
- Implements express-checkout feature flag
- Validates users and products via service calls
- Endpoints: POST /orders, GET /orders/{id}

### Feature Flag Architecture

```mermaid
graph LR
    Request[API Request with User ID]
    Service[Service Layer]
    FlagClient[LaunchDarkly Client]
    FlagService[LaunchDarkly Cloud]
    
    Request --> Service
    Service --> FlagClient
    FlagClient -.->|Cached/Real-time| FlagService
    FlagClient --> Service
    Service --> Response[Feature-aware Response]
```

## Components and Interfaces

### User Service Components

**User Entity**
```java
class User {
    String id;           // Unique identifier (UUID)
    String name;         // User full name
    String email;        // User email
    String tier;         // User tier: "free", "premium", "enterprise"
    LocalDateTime createdAt;
}
```

**UserController**
- `POST /users`: Create new user
- `GET /users/{id}`: Retrieve user by ID
- `GET /users`: List all users

**UserService**
- `createUser(UserRequest)`: Creates and stores user
- `getUserById(String id)`: Retrieves user or throws UserNotFoundException
- `getAllUsers()`: Returns all users

**UserRepository**
- In-memory storage using ConcurrentHashMap
- Thread-safe operations for demo purposes

### Product Service Components

**Product Entity**
```java
class Product {
    String id;           // Unique identifier (UUID)
    String name;         // Product name
    String description;  // Basic description
    BigDecimal price;    // Product price
    
    // Enhanced fields (only returned when flag enabled)
    String category;     // Product category
    List<String> tags;   // Product tags
    String imageUrl;     // Product image URL
}
```

**ProductController**
- `GET /products/{id}`: Retrieve product by ID (feature-flag aware)
- `GET /products`: List all products (feature-flag aware)
- Accepts optional `userId` query parameter for flag evaluation

**ProductService**
- `getProductById(String id, String userId)`: Retrieves product with flag-aware formatting
- `getAllProducts(String userId)`: Returns all products with flag-aware formatting
- `evaluateEnhancedDisplay(String userId)`: Evaluates enhanced-product-display flag

**FeatureFlagService (Product Service)**
- `isEnhancedDisplayEnabled(String userId)`: Evaluates flag using LaunchDarkly client
- Initializes LaunchDarkly client with SDK key
- Builds user context for flag evaluation

### Order Service Components

**Order Entity**
```java
class Order {
    String id;              // Unique identifier (UUID)
    String userId;          // Reference to user
    String productId;       // Reference to product
    int quantity;           // Order quantity
    BigDecimal totalPrice;  // Calculated total
    boolean expressCheckout; // Flag indicating checkout type used
    LocalDateTime createdAt;
}
```

**OrderController**
- `POST /orders`: Create new order (feature-flag aware)
- `GET /orders/{id}`: Retrieve order by ID

**OrderService**
- `createOrder(OrderRequest)`: Creates order with validation and flag evaluation
- `getOrderById(String id)`: Retrieves order or throws OrderNotFoundException
- `validateUser(String userId)`: Calls User Service to validate user exists
- `validateProduct(String productId)`: Calls Product Service to validate product exists
- `evaluateExpressCheckout(String userId)`: Evaluates express-checkout flag
- `processStandardCheckout(OrderRequest)`: Standard multi-step validation
- `processExpressCheckout(OrderRequest)`: Simplified single-step processing

**FeatureFlagService (Order Service)**
- `isExpressCheckoutEnabled(String userId)`: Evaluates flag using LaunchDarkly client
- Initializes LaunchDarkly client with SDK key
- Builds user context for flag evaluation

**ServiceClient**
- `getUserById(String userId)`: REST call to User Service
- `getProductById(String productId)`: REST call to Product Service
- Uses RestTemplate with proper error handling

## Data Models

### API Request/Response Models

**UserRequest**
```java
{
    "name": "string",
    "email": "string",
    "tier": "string"  // "free", "premium", or "enterprise"
}
```

**UserResponse**
```java
{
    "id": "string",
    "name": "string",
    "email": "string",
    "tier": "string",
    "createdAt": "ISO-8601 timestamp"
}
```

**ProductResponse (Basic - Flag Disabled)**
```java
{
    "id": "string",
    "name": "string",
    "description": "string",
    "price": "decimal"
}
```

**ProductResponse (Enhanced - Flag Enabled)**
```java
{
    "id": "string",
    "name": "string",
    "description": "string",
    "price": "decimal",
    "category": "string",
    "tags": ["string"],
    "imageUrl": "string",
    "enhanced": true  // Indicator that enhanced display is active
}
```

**OrderRequest**
```java
{
    "userId": "string",
    "productId": "string",
    "quantity": "integer"
}
```

**OrderResponse**
```java
{
    "id": "string",
    "userId": "string",
    "productId": "string",
    "quantity": "integer",
    "totalPrice": "decimal",
    "expressCheckout": "boolean",
    "createdAt": "ISO-8601 timestamp"
}
```

### LaunchDarkly Configuration

**Flag Definitions**

1. **enhanced-product-display**
   - Type: Boolean
   - Default: false
   - Targeting: User-based with percentage rollout
   - Purpose: Control enhanced product information display

2. **express-checkout**
   - Type: Boolean
   - Default: false
   - Targeting: User-based with percentage rollout
   - Purpose: Enable simplified checkout workflow

**User Context Structure**
```java
LDContext context = LDContext.builder(userId)
    .set("email", userEmail)
    .set("tier", userTier)
    .build();
```

### Configuration Properties

**application.yml (All Services)**
```yaml
server:
  port: ${SERVICE_PORT}

spring:
  application:
    name: ${SERVICE_NAME}

launchdarkly:
  sdk-key: ${LAUNCHDARKLY_SDK_KEY}
  
services:
  user-service:
    url: http://localhost:8081
  product-service:
    url: http://localhost:8082
  order-service:
    url: http://localhost:8083
```

## Correctness Properties

*A property is a characteristic or behavior that should hold true across all valid executions of a system—essentially, a formal statement about what the system should do. Properties serve as the bridge between human-readable specifications and machine-verifiable correctness guarantees.*

### Property 1: User Creation Uniqueness
*For any* user creation request, the created user should have a unique ID that differs from all existing user IDs.
**Validates: Requirements 1.3**

### Property 2: User Retrieval Consistency
*For any* created user, retrieving that user by ID should return the same user data that was created.
**Validates: Requirements 1.1, 1.2**

### Property 3: Product Display Consistency
*For any* user and product, evaluating the enhanced-product-display flag multiple times for the same user should return consistent results.
**Validates: Requirements 5.3**

### Property 4: Enhanced Display Content
*For any* product, when enhanced-product-display is enabled, the response should contain all basic fields plus category, tags, and imageUrl fields.
**Validates: Requirements 6.2**

### Property 5: Basic Display Content
*For any* product, when enhanced-product-display is disabled, the response should contain only name, description, and price fields.
**Validates: Requirements 6.3**

### Property 6: Express Checkout Flag Consistency
*For any* user, evaluating the express-checkout flag multiple times for the same user should return consistent results.
**Validates: Requirements 5.3**

### Property 7: Order Creation Validation
*For any* order request with a non-existent user ID, the order creation should fail with a user not found error.
**Validates: Requirements 8.3**

### Property 8: Product Validation in Orders
*For any* order request with a non-existent product ID, the order creation should fail with a product not found error.
**Validates: Requirements 8.4**

### Property 9: Express Checkout Indicator
*For any* order created when express-checkout is enabled, the order response should have expressCheckout set to true.
**Validates: Requirements 7.5**

### Property 10: Standard Checkout Indicator
*For any* order created when express-checkout is disabled, the order response should have expressCheckout set to false.
**Validates: Requirements 7.3**

### Property 11: Service Independence
*For any* service, starting the service should successfully initialize the LaunchDarkly client connection.
**Validates: Requirements 4.2, 4.3, 4.4**

### Property 12: Rollout Percentage Boundaries
*For any* feature flag, when rollout percentage is 0%, the flag should evaluate to false for all users.
**Validates: Requirements 5.5**

### Property 13: Full Rollout
*For any* feature flag, when rollout percentage is 100%, the flag should evaluate to true for all users.
**Validates: Requirements 5.6**

## Error Handling

### Error Response Format

All services return consistent error responses:

```java
{
    "timestamp": "ISO-8601 timestamp",
    "status": "HTTP status code",
    "error": "Error type",
    "message": "Human-readable error message",
    "path": "Request path"
}
```

### Error Scenarios

**User Service**
- `404 UserNotFoundException`: User ID not found
- `400 BadRequestException`: Invalid user data (missing required fields)

**Product Service**
- `404 ProductNotFoundException`: Product ID not found
- `500 FeatureFlagException`: LaunchDarkly client initialization or evaluation failure

**Order Service**
- `404 UserNotFoundException`: User validation failed (user doesn't exist)
- `404 ProductNotFoundException`: Product validation failed (product doesn't exist)
- `400 BadRequestException`: Invalid order data (negative quantity, missing fields)
- `503 ServiceUnavailableException`: User Service or Product Service unreachable
- `500 FeatureFlagException`: LaunchDarkly client initialization or evaluation failure

### Resilience Patterns

**Circuit Breaker**: Not implemented in demo (would use Resilience4j in production)

**Fallback Behavior**:
- If LaunchDarkly is unavailable, flags default to `false` (safe default)
- If User/Product Service is unavailable, Order Service returns 503 with clear error message

**Retry Logic**: Not implemented in demo (would use Resilience4j in production)

## Testing Strategy

### Unit Testing

**Focus Areas**:
- Service layer business logic
- Feature flag evaluation logic
- Error handling and validation
- Request/response mapping

**Example Unit Tests**:
- UserService: Test user creation, retrieval, and validation
- ProductService: Test product retrieval with flag enabled/disabled
- OrderService: Test order creation with various flag states
- FeatureFlagService: Test flag evaluation with mocked LaunchDarkly client

### Property-Based Testing

**Configuration**:
- Library: jqwik (Java property-based testing)
- Minimum iterations: 100 per property test
- Each test tagged with: **Feature: feature-flag-microservices, Property {N}: {description}**

**Property Test Examples**:

1. **User ID Uniqueness**: Generate multiple user creation requests, verify all IDs are unique
2. **Flag Consistency**: Generate random user IDs, verify flag evaluation returns same result across multiple calls
3. **Enhanced Display Fields**: Generate random products, verify enhanced response contains all required fields when flag is true
4. **Order Validation**: Generate random order requests with invalid user/product IDs, verify all fail appropriately

### Integration Testing

**Focus Areas**:
- End-to-end API flows
- Inter-service communication
- LaunchDarkly integration (using test SDK key)
- Error propagation across services

**Example Integration Tests**:
- Create user → Create order with that user → Verify order created
- Create order with non-existent user → Verify 404 error
- Toggle feature flag → Verify product response changes
- Test gradual rollout with multiple users

### Manual Testing / Demo Scenarios

**Scenario 1: Safe Deployment**
1. Deploy all services with flags disabled (0% rollout)
2. Verify basic functionality works
3. Gradually increase rollout to 25%, 50%, 75%, 100%
4. Demonstrate no service restart required

**Scenario 2: Gradual Rollout**
1. Create 10 test users
2. Set enhanced-product-display to 30% rollout
3. Call product API for each user
4. Verify approximately 3 users see enhanced display
5. Verify same users consistently see same experience

**Scenario 3: Feature Toggle**
1. Enable express-checkout for specific user
2. Create order → Verify express checkout used
3. Disable express-checkout for that user
4. Create another order → Verify standard checkout used
5. Demonstrate instant toggle without restart

## External Dependencies and Setup

### LaunchDarkly Setup

**Prerequisites**:
1. Create free LaunchDarkly account at https://launchdarkly.com
2. Create new project: "Feature Flag Demo"
3. Create two feature flags:
   - `enhanced-product-display` (Boolean)
   - `express-checkout` (Boolean)
4. Copy SDK key from Account Settings → Projects → [Your Project] → Environments → [Environment]

**Flag Configuration**:
```
Flag: enhanced-product-display
- Type: Boolean
- Variations: true, false
- Default rule: Percentage rollout (adjustable)
- Targeting: Individual users or percentage

Flag: express-checkout
- Type: Boolean
- Variations: true, false
- Default rule: Percentage rollout (adjustable)
- Targeting: Individual users or percentage
```

### Environment Variables

Each service requires:
```bash
LAUNCHDARKLY_SDK_KEY=sdk-your-key-here
SERVICE_PORT=8081|8082|8083
SERVICE_NAME=user-service|product-service|order-service
```

### Maven Dependencies

**All Services**:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
<dependency>
    <groupId>com.launchdarkly</groupId>
    <artifactId>launchdarkly-java-server-sdk</artifactId>
    <version>6.3.0</version>
</dependency>
<dependency>
    <groupId>org.springdoc</groupId>
    <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
    <version>2.2.0</version>
</dependency>
```

**Testing Dependencies**:
```xml
<dependency>
    <groupId>net.jqwik</groupId>
    <artifactId>jqwik</artifactId>
    <version>1.7.4</version>
    <scope>test</scope>
</dependency>
```

### Running the System

**Start Services**:
```bash
# Terminal 1 - User Service
cd user-service
export LAUNCHDARKLY_SDK_KEY=your-key
mvn spring-boot:run

# Terminal 2 - Product Service
cd product-service
export LAUNCHDARKLY_SDK_KEY=your-key
mvn spring-boot:run

# Terminal 3 - Order Service
cd order-service
export LAUNCHDARKLY_SDK_KEY=your-key
mvn spring-boot:run
```

**Access Points**:
- User Service: http://localhost:8081
- Product Service: http://localhost:8082
- Order Service: http://localhost:8083
- Swagger UI: http://localhost:808{1,2,3}/swagger-ui.html

### Demo Script

**Setup**:
1. Start all three services
2. Configure LaunchDarkly flags to 0% rollout
3. Create sample data (users and products)

**Demo Flow**:
```bash
# Create users
curl -X POST http://localhost:8081/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","email":"alice@example.com","tier":"premium"}'

# Create products (seed data loaded on startup)
curl http://localhost:8082/products

# Test basic order creation
curl -X POST http://localhost:8083/orders \
  -H "Content-Type: application/json" \
  -d '{"userId":"<user-id>","productId":"<product-id>","quantity":2}'

# Enable enhanced-product-display at 50%
# (Change in LaunchDarkly dashboard)

# Test product display for multiple users
curl "http://localhost:8082/products/<product-id>?userId=<user-id>"

# Enable express-checkout at 100%
# (Change in LaunchDarkly dashboard)

# Create order and observe express checkout
curl -X POST http://localhost:8083/orders \
  -H "Content-Type: application/json" \
  -d '{"userId":"<user-id>","productId":"<product-id>","quantity":1}'
```

## Documentation Deliverables

### README.md
- System overview and architecture
- Prerequisites and setup instructions
- LaunchDarkly configuration guide
- Running the services
- API documentation links
- Demo scenarios with example commands

### DEMO.md
- Step-by-step demonstration guide
- Expected outputs for each scenario
- Screenshots of LaunchDarkly dashboard
- Explanation of feature flag benefits

### API Documentation
- Swagger/OpenAPI specs for each service
- Available at /swagger-ui.html on each service
- Request/response examples
- Error codes and meanings
