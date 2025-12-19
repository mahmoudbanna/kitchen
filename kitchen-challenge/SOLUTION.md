# Kitchen Challenge Solution

## Overview

This solution implements a real-time food order fulfillment system that efficiently manages kitchen operations with optimal storage allocation and order lifecycle tracking.

## Architecture

### Core Components

1. **Command Line Interface (PicoCLI)**
   - Clean argument parsing with built-in validation
   - Automatic help generation and error handling
   - Separate `CommandLineRunner` class for testability
   - Process exits automatically after completion

2. **Kitchen Service**
   - Thread-safe operations using `ConcurrentHashMap` and `ReentrantReadWriteLock`
   - Smart placement algorithm with fallback strategies
   - FIFO discard strategy for optimal performance

3. **Database Layer**
   - H2 in-memory database with JPA/Hibernate
   - HikariCP connection pooling
   - Real-time action persistence and audit trail

4. **REST API Layer**
   - Complete CRUD operations for orders
   - Simulation endpoint for HTTP-based testing
   - Action history tracking

## Key Design Decisions

### Storage Management
- **Heater**: 6 capacity (hot orders)
- **Cooler**: 6 capacity (cold orders)
- **Shelf**: 12 capacity (any temperature, 2x degradation)

### Placement Algorithm
1. Try ideal temperature location first
2. Use shelf if ideal location is full
3. When shelf is full, try to move existing orders to their ideal locations
4. Discard oldest shelf order as last resort

### Discard Strategy: FIFO
- **O(1) Time Complexity**: Remove first order from shelf list
- **Fairness**: Longest-waiting orders removed first
- **Compliance**: No invalid moves when shelf has capacity

### Thread Safety
- `ConcurrentHashMap` for order storage
- `ReentrantReadWriteLock` for coordinated access
- Atomic operations for all kitchen actions

## Command Line Usage

### Basic Execution
```bash
java -jar target/kitchen-challenge-1.0.0.jar --auth <token>
```

### Advanced Options
```bash
java -jar target/kitchen-challenge-1.0.0.jar \
  --auth <token> \
  --rate 5 \
  --min-pickup 2 \
  --max-pickup 10 \
  --seed 12345
```

### Exit Behavior
- **Success**: Exit code 0
- **Failure**: Exit code 1
- **Invalid arguments**: Exit code 2

## REST API Examples

### Run Simulation
```bash
curl -X POST "http://localhost:8080/api/simulate?auth=<token>&rate=2&minPickup=4&maxPickup=8"
```

### Order Management
```bash
# Place order
curl -X POST "http://localhost:8080/api/orders" \
  -H "Content-Type: application/json" \
  -d '{"id": "order1", "name": "Pizza", "temperature": "hot", "freshnessDuration": 120, "price": 15.99}'

# Get order
curl "http://localhost:8080/api/orders/order1"

# Pickup order
curl -X DELETE "http://localhost:8080/api/orders/order1"

# Get all orders
curl "http://localhost:8080/api/orders"

# Get action history
curl "http://localhost:8080/api/actions"
```

## Performance Optimizations

### Database
- Connection pooling with HikariCP
- Batch operations for action persistence
- Indexed queries for fast lookups

### Memory Management
- Efficient data structures (`ConcurrentHashMap`, `LinkedList`)
- Minimal object creation during operations
- Proper cleanup of expired orders

### Concurrency
- Read-write locks for optimal concurrent access
- Non-blocking operations where possible
- Asynchronous simulation execution

## Error Handling

### Command Line
- PicoCLI provides built-in validation
- Clear error messages for missing parameters
- Graceful handling of API failures

### Kitchen Operations
- Validation before order placement
- Safe fallback strategies
- Comprehensive logging

### API Layer
- HTTP status codes for different scenarios
- Structured error responses
- Request validation

## Testing Strategy

### Unit Tests
- `CommandLineRunnerTest`: PicoCLI integration testing
- `KitchenServiceTest`: Core business logic
- `ActionRepositoryTest`: Database operations

### Integration Tests
- End-to-end simulation testing
- REST API validation
- Database persistence verification

### Test Coverage
- All service layers covered
- Edge cases and error conditions
- Concurrent operation testing

## Compliance & Validation

### Challenge Server Rules
- No moves when shelf has available capacity
- Proper action sequencing and timing
- Accurate microsecond timestamps

### Data Integrity
- All actions persisted to database
- Complete audit trail maintained
- Order state consistency guaranteed

## Deployment

### Local Development
```bash
mvn clean package
java -jar target/kitchen-challenge-1.0.0.jar --auth <token>
```

### Docker
```bash
docker build -t kitchen-challenge .
docker run -p 8080:8080 kitchen-challenge --auth <token>
```

### Web Service Mode
```bash
java -jar target/kitchen-challenge-1.0.0.jar
# Server starts on http://localhost:8080
```

## Monitoring & Observability

### Logging
- Structured logging with SLF4J
- Action-level tracing
- Performance metrics

### Database
- H2 console available in development
- Query performance monitoring
- Connection pool metrics

### API Metrics
- Request/response logging
- Error rate tracking
- Response time monitoring
