# Kitchen Challenge Solution

A real-time food order fulfillment system built with Java 21 and Spring Boot, featuring PicoCLI command-line interface and comprehensive REST APIs.

## Build and Run

### Prerequisites
- Java 21
- Maven 3.6+
- Docker (optional)

### Build
```bash
mvn clean package
```

### Run Command Line Harness
```bash
java -jar target/kitchen-challenge-1.0.0.jar --auth <your-token>
```

**Command Line Options:**
- `--auth <token>` (required): Authentication token for challenge API
- `--rate <orders-per-second>` (default: 2): Order placement rate
- `--min-pickup <seconds>` (default: 4): Minimum pickup time
- `--max-pickup <seconds>` (default: 8): Maximum pickup time  
- `--seed <number>` (optional): Random seed for deterministic results

**Examples:**
```bash
# Basic usage
java -jar target/kitchen-challenge-1.0.0.jar --auth abc123

# Custom parameters
java -jar target/kitchen-challenge-1.0.0.jar --auth abc123 --rate 5 --min-pickup 2 --max-pickup 10

# With seed for reproducible results
java -jar target/kitchen-challenge-1.0.0.jar --auth abc123 --seed 12345
```

### Run as Web Service
```bash
java -jar target/kitchen-challenge-1.0.0.jar
```

## REST APIs

### Simulation API
**Run Complete Challenge Simulation:**
```bash
curl -X POST "http://localhost:8080/api/simulate?auth=<token>&rate=2&minPickup=4&maxPickup=8"
```

**Response includes:**
- `submissionResult`: Challenge submission response
- `orders`: All orders with current status and location
- `actions`: Complete action history (place/pickup/move/discard)

### Order Management APIs

**Place Order:**
```bash
curl -X POST "http://localhost:8080/api/orders" \
  -H "Content-Type: application/json" \
  -d '{
    "id": "order1",
    "name": "Pizza", 
    "temperature": "hot",
    "freshnessDuration": 120,
    "price": 15.99
  }'
```

**Get Specific Order:**
```bash
curl "http://localhost:8080/api/orders/order1"
```

**Get All Orders:**
```bash
curl "http://localhost:8080/api/orders"
```

**Pickup Order:**
```bash
curl -X DELETE "http://localhost:8080/api/orders/order1"
```

### Action History API
**Get All Kitchen Actions:**
```bash
curl "http://localhost:8080/api/actions"
```

### Docker
```bash
docker build -t kitchen-challenge .
docker run -p 8080:8080 kitchen-challenge --auth <token>
```

## Architecture

### Command Line Interface
- **PicoCLI Integration**: Clean argument parsing with built-in validation and help generation
- **Separate CommandLineRunner**: Isolated command-line logic for better testability
- **Automatic Exit**: Process terminates after command completion with appropriate exit codes

### Database Persistence
- **H2 In-Memory Database**: Fast, embedded database with automatic schema generation
- **HikariCP Connection Pooling**: Optimized database performance (max 10 connections, min 2 idle)
- **JPA Entities**: OrderEntity, StoredOrderEntity, and ActionEntity with proper relationships
- **Custom Repositories**: JPQL queries for efficient data access

### Action Tracking & Audit Trail
- **ActionEntity**: Stores timestamp, order ID, action type (place/pickup/move/discard), and target location
- **Real-time Persistence**: Actions saved to database immediately when they occur
- **Complete History**: Full audit trail available through REST API
- **ActionRepository**: CRUD operations and query methods for action retrieval

### Kitchen Operations
- **Thread-Safe Operations**: Uses `ConcurrentHashMap` and `ReentrantReadWriteLock`
- **Storage Management**: Separate containers for heater (6), cooler (6), and shelf (12)
- **Smart Placement Logic**: 
  1. Try ideal temperature location first
  2. Use shelf if ideal location full
  3. Move existing orders from shelf to make room (only when shelf is full)
  4. Discard oldest shelf order as last resort

### Discard Strategy
**FIFO (First In, First Out)** strategy for optimal performance:
- **O(1) Time Complexity**: Simply remove first order from shelf list
- **Fairness**: Orders waiting longest are removed first
- **Predictable**: Consistent, easy-to-test behavior
- **Compliance**: No invalid moves when shelf has available capacity

### Real-time Processing
- **Asynchronous Execution**: Order placement and pickup using `ScheduledExecutorService`
- **CompletableFuture**: Non-blocking simulation execution
- **Concurrent Safety**: Thread-safe operations across all components

### REST API Layer
- **Complete CRUD**: Full order management endpoints
- **Simulation Endpoint**: Run complete challenge simulations via HTTP
- **Action History**: Query all kitchen operations
- **JSON Responses**: Structured data with order status and locations

## Configuration

**Database Configuration:**
- URL: `jdbc:h2:mem:kitchendb`
- Connection Pool: HikariCP (max 10, min 2 idle)
- JPA: Hibernate with automatic DDL generation

**Storage Capacities:**
- Heater: 6 orders (hot items)
- Cooler: 6 orders (cold items)  
- Shelf: 12 orders (any temperature, 2x degradation)

## Testing

**Run All Tests:**
```bash
mvn test
```

**Run Specific Test:**
```bash
mvn test -Dtest=CommandLineRunnerTest
```

**Test Coverage:**
- Unit tests for all service layers
- Command-line interface testing
- Repository integration tests
- Action persistence validation
