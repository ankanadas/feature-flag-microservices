# Feature Flag Microservices Demo

A demonstration of feature flag capabilities using three Spring Boot microservices integrated with LaunchDarkly. This project showcases gradual rollout, enabling features for a percentage of users without redeployment.

## Architecture

The system consists of three microservices:

- **User Service** (Port 8081) - Manages user profiles and metadata
- **Product Service** (Port 8082) - Manages product catalog with enhanced display feature
- **Order Service** (Port 8083) - Processes orders with express checkout feature

```
┌─────────────┐
│   Client    │
└──────┬──────┘
       │
       ├──────────────┬──────────────┬──────────────┐
       │              │              │              │
       v              v              v              │
┌──────────┐   ┌──────────┐   ┌──────────┐         │
│   User   │   │ Product  │   │  Order   │         │
│ Service  │   │ Service  │   │ Service  │         │
│  :8081   │   │  :8082   │   │  :8083   │         │
└────┬─────┘   └────┬─────┘   └────┬─────┘         │
     │              │              │                │
     │              │              └────────┬───────┘
     │              │                       │
     └──────────────┴───────────────────────┘
                    │
                    v
            ┌───────────────┐
            │ LaunchDarkly  │
            └───────────────┘
```

## Feature Flags

### 1. Enhanced Product Display
- **Flag Name**: `enhanced-product-display`
- **Service**: Product Service
- **Purpose**: Gradually roll out enhanced product information (category, tags, images)
- **Behavior**: 
  - Enabled: Returns full product details with metadata
  - Disabled: Returns basic product info (name, description, price)

### 2. Express Checkout
- **Flag Name**: `express-checkout`
- **Service**: Order Service
- **Purpose**: Enable simplified checkout workflow for selected users
- **Behavior**:
  - Enabled: Single-step checkout process
  - Disabled: Standard multi-step checkout with full validation

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- LaunchDarkly account (free tier available)

## LaunchDarkly Setup

1. **Create Account**
   - Sign up at https://launchdarkly.com
   - Create a new project: "Feature Flag Demo"

2. **Create Feature Flags**
   
   Create two boolean feature flags:
   
   **Flag 1: enhanced-product-display**
   - Type: Boolean
   - Default variation: false
   - Targeting: User-based with percentage rollout
   
   **Flag 2: express-checkout**
   - Type: Boolean
   - Default variation: false
   - Targeting: User-based with percentage rollout

3. **Get SDK Key**
   - Navigate to: Account Settings → Projects → [Your Project] → Environments → [Environment]
   - Copy the SDK key (starts with `sdk-`)

## Running the Services

### Set Environment Variable

Export your LaunchDarkly SDK key:

```bash
export LAUNCHDARKLY_SDK_KEY=sdk-your-key-here
```

### Start Services

Open three terminal windows and run:

**Terminal 1 - User Service:**
```bash
cd user-service
mvn spring-boot:run
```

**Terminal 2 - Product Service:**
```bash
cd product-service
mvn spring-boot:run
```

**Terminal 3 - Order Service:**
```bash
cd order-service
mvn spring-boot:run
```

### Verify Services

Check health endpoints:
```bash
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
```

## API Documentation

Swagger UI is available for each service:

- User Service: http://localhost:8081/swagger-ui.html
- Product Service: http://localhost:8082/swagger-ui.html
- Order Service: http://localhost:8083/swagger-ui.html

## API Endpoints

### User Service

**Create User**
```bash
curl -X POST http://localhost:8081/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice Johnson",
    "email": "alice@example.com",
    "tier": "premium"
  }'
```

**Get User**
```bash
curl http://localhost:8081/users/{userId}
```

**List All Users**
```bash
curl http://localhost:8081/users
```

### Product Service

**Get Product (with feature flag)**
```bash
# Without userId - basic display
curl http://localhost:8082/products/{productId}

# With userId - feature flag evaluated
curl "http://localhost:8082/products/{productId}?userId={userId}"
```

**List All Products**
```bash
curl "http://localhost:8082/products?userId={userId}"
```

### Order Service

**Create Order**
```bash
curl -X POST http://localhost:8083/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "{userId}",
    "productId": "{productId}",
    "quantity": 2
  }'
```

**Get Order**
```bash
curl http://localhost:8083/orders/{orderId}
```

## Demo Scenarios

See [DEMO.md](DEMO.md) for detailed demonstration scenarios including:
- Safe deployment with feature flags
- Gradual rollout configuration
- Feature toggle without redeployment

## Why Feature Flags?

Feature flags provide several benefits in microservice architectures:

1. **Safe Deployments**: Deploy code with features disabled, enable gradually
2. **Gradual Rollout**: Test features with a percentage of users before full release
3. **Instant Rollback**: Disable problematic features without redeployment
4. **A/B Testing**: Compare different feature variations
5. **Decoupled Deployment**: Separate code deployment from feature release

## Building the Project

Build all services:
```bash
mvn clean install
```

Build individual service:
```bash
cd user-service
mvn clean package
```

## Troubleshooting

**LaunchDarkly Connection Issues**
- Verify SDK key is correct
- Check internet connectivity
- Review service logs for initialization errors

**Service Communication Errors**
- Ensure all services are running
- Check port availability (8081, 8082, 8083)
- Verify service URLs in order-service configuration

**Feature Flags Not Working**
- Confirm flags are created in LaunchDarkly dashboard
- Check flag names match exactly: `enhanced-product-display`, `express-checkout`
- Verify userId is being passed in requests

## Project Structure

```
feature-flag-demo/
├── user-service/
│   ├── src/main/java/com/demo/userservice/
│   └── pom.xml
├── product-service/
│   ├── src/main/java/com/demo/productservice/
│   └── pom.xml
├── order-service/
│   ├── src/main/java/com/demo/orderservice/
│   └── pom.xml
├── pom.xml (parent)
└── README.md
```

## License

This is a demonstration project for educational purposes.
