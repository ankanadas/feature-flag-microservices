# Feature Flag Demo Scenarios

This guide walks through three demonstration scenarios that showcase the power of feature flags in microservice architectures.

## Prerequisites

- All three services running (User, Product, Order)
- LaunchDarkly account configured with both feature flags
- `jq` installed for JSON parsing (optional but recommended)

## Setup

1. Start all services with your LaunchDarkly SDK key
2. Set both flags to 0% rollout in LaunchDarkly dashboard
3. Create test data

### Create Test Users

```bash
# Create User 1
USER1=$(curl -s -X POST http://localhost:8081/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice Johnson",
    "email": "alice@example.com",
    "tier": "premium"
  }' | jq -r '.id')

echo "User 1 ID: $USER1"

# Create User 2
USER2=$(curl -s -X POST http://localhost:8081/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Bob Smith",
    "email": "bob@example.com",
    "tier": "free"
  }' | jq -r '.id')

echo "User 2 ID: $USER2"

# Create User 3
USER3=$(curl -s -X POST http://localhost:8081/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Carol White",
    "email": "carol@example.com",
    "tier": "enterprise"
  }' | jq -r '.id')

echo "User 3 ID: $USER3"
```

### Get Product IDs

```bash
# List products and get first product ID
PRODUCT1=$(curl -s http://localhost:8082/products | jq -r '.[0].id')
echo "Product 1 ID: $PRODUCT1"
```

---

## Scenario 1: Safe Deployment

**Goal**: Demonstrate deploying code with features disabled, then gradually enabling them.

### Step 1: Verify Feature is Disabled (0% Rollout)

In LaunchDarkly dashboard:
- Set `enhanced-product-display` to 0% rollout

Test product display:
```bash
curl "http://localhost:8082/products/$PRODUCT1?userId=$USER1" | jq
```

**Expected Output**: Basic product info only (name, description, price)
```json
{
  "id": "...",
  "name": "Laptop Pro",
  "description": "High-performance laptop for professionals",
  "price": 1299.99
}
```

### Step 2: Enable for 25% of Users

In LaunchDarkly dashboard:
- Change `enhanced-product-display` to 25% rollout
- Wait 5-10 seconds for SDK to sync

Test with multiple users:
```bash
echo "User 1:"
curl -s "http://localhost:8082/products/$PRODUCT1?userId=$USER1" | jq '.enhanced'

echo "User 2:"
curl -s "http://localhost:8082/products/$PRODUCT1?userId=$USER2" | jq '.enhanced'

echo "User 3:"
curl -s "http://localhost:8082/products/$PRODUCT1?userId=$USER3" | jq '.enhanced'
```

**Expected**: Approximately 1 out of 3 users sees `"enhanced": true`

### Step 3: Increase to 50% Rollout

In LaunchDarkly dashboard:
- Change to 50% rollout
- No service restart required!

Test again:
```bash
for user in $USER1 $USER2 $USER3; do
  echo "Testing user: $user"
  curl -s "http://localhost:8082/products/$PRODUCT1?userId=$user" | jq '.enhanced'
done
```

**Expected**: Approximately 50% show enhanced display

### Step 4: Full Rollout (100%)

In LaunchDarkly dashboard:
- Change to 100% rollout

Test:
```bash
curl "http://localhost:8082/products/$PRODUCT1?userId=$USER1" | jq
```

**Expected Output**: Full product details with enhanced fields
```json
{
  "id": "...",
  "name": "Laptop Pro",
  "description": "High-performance laptop for professionals",
  "price": 1299.99,
  "category": "Electronics",
  "tags": ["laptop", "computer", "professional"],
  "imageUrl": "https://example.com/images/laptop-pro.jpg",
  "enhanced": true
}
```

**Key Takeaway**: Feature was deployed with code but controlled via configuration. No redeployment needed to change rollout percentage.

---

## Scenario 2: Gradual Rollout

**Goal**: Demonstrate consistent user experience during gradual rollout.

### Step 1: Set 30% Rollout

In LaunchDarkly dashboard:
- Set `enhanced-product-display` to 30% rollout

### Step 2: Test Consistency

Call the API multiple times for the same user:
```bash
echo "Testing User 1 - 5 times:"
for i in {1..5}; do
  curl -s "http://localhost:8082/products/$PRODUCT1?userId=$USER1" | jq '.enhanced'
done
```

**Expected**: Same result every time (either always `true` or always `null`)

### Step 3: Test Different Users

```bash
echo "Testing 10 different users:"
for i in {1..10}; do
  # Create temporary user
  TEMP_USER=$(curl -s -X POST http://localhost:8081/users \
    -H "Content-Type: application/json" \
    -d "{
      \"name\": \"Test User $i\",
      \"email\": \"test$i@example.com\",
      \"tier\": \"free\"
    }" | jq -r '.id')
  
  ENHANCED=$(curl -s "http://localhost:8082/products/$PRODUCT1?userId=$TEMP_USER" | jq '.enhanced')
  echo "User $i: $ENHANCED"
done
```

**Expected**: Approximately 30% show `true`, 70% show `null`

**Key Takeaway**: 
- Each user gets consistent experience
- Rollout percentage controls how many users see the feature
- Perfect for testing with real users before full release

---

## Scenario 3: Feature Toggle (Instant On/Off)

**Goal**: Demonstrate instant feature disable without redeployment (kill switch).

### Step 1: Enable Express Checkout

In LaunchDarkly dashboard:
- Set `express-checkout` to 100% rollout

### Step 2: Create Order with Express Checkout

```bash
curl -X POST http://localhost:8083/orders \
  -H "Content-Type: application/json" \
  -d "{
    \"userId\": \"$USER1\",
    \"productId\": \"$PRODUCT1\",
    \"quantity\": 2
  }" | jq
```

**Expected Output**: Order with `"expressCheckout": true`
```json
{
  "id": "...",
  "userId": "...",
  "productId": "...",
  "quantity": 2,
  "totalPrice": 2599.98,
  "expressCheckout": true,
  "createdAt": "..."
}
```

### Step 3: Disable Feature Instantly

In LaunchDarkly dashboard:
- Set `express-checkout` to 0% rollout
- Wait 5-10 seconds for SDK to sync
- **No service restart!**

### Step 4: Create Another Order

```bash
curl -X POST http://localhost:8083/orders \
  -H "Content-Type: application/json" \
  -d "{
    \"userId\": \"$USER1\",
    \"productId\": \"$PRODUCT1\",
    \"quantity\": 1
  }" | jq
```

**Expected Output**: Order with `"expressCheckout": false`
```json
{
  "id": "...",
  "userId": "...",
  "productId": "...",
  "quantity": 1,
  "totalPrice": 1299.99,
  "expressCheckout": false,
  "createdAt": "..."
}
```

### Step 5: Re-enable Instantly

In LaunchDarkly dashboard:
- Set `express-checkout` back to 100%
- Wait 5-10 seconds

Create another order and verify `expressCheckout` is `true` again.

**Key Takeaway**: 
- Features can be toggled on/off instantly
- No code deployment required
- Perfect for emergency rollback scenarios
- Services continue running without interruption

---

## Advanced: User Targeting

LaunchDarkly supports targeting specific users or user segments.

### Target Specific User

In LaunchDarkly dashboard:
1. Go to `enhanced-product-display` flag
2. Add individual targeting rule
3. Target user by key (use one of your user IDs)
4. Set variation to `true` for that user
5. Set default rule to 0%

Test:
```bash
# Targeted user - should see enhanced display
curl "http://localhost:8082/products/$PRODUCT1?userId=$USER1" | jq '.enhanced'

# Other users - should not see enhanced display
curl "http://localhost:8082/products/$PRODUCT1?userId=$USER2" | jq '.enhanced'
```

---

## Benefits Demonstrated

1. **Safe Deployments**: Deploy code with features off, enable gradually
2. **Gradual Rollout**: Test with percentage of users before full release
3. **Instant Control**: Toggle features on/off without redeployment
4. **Consistent Experience**: Same user always gets same feature state
5. **Zero Downtime**: All changes happen without service restart
6. **Risk Mitigation**: Quick rollback if issues detected

## Monitoring in LaunchDarkly

In the LaunchDarkly dashboard, you can:
- See real-time flag evaluation counts
- Monitor which users are seeing which variations
- Track flag changes over time
- Set up alerts for flag changes

## Cleanup

To reset for another demo:
```bash
# Set all flags to 0% in LaunchDarkly dashboard
# Restart services to clear in-memory data
```

## Next Steps

- Experiment with custom targeting rules
- Try A/B testing with multiple variations
- Integrate with monitoring/analytics tools
- Explore LaunchDarkly's experimentation features
