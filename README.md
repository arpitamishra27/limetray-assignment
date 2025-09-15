# Food Delivery Service - Backend API

A scalable Spring Boot backend service for processing food delivery orders with asynchronous processing capabilities.

## Features

- **Order Management**: Create, retrieve, and update orders with full CRUD operations
- **Pagination**: Efficient pagination for large datasets
- **Async Processing**: In-memory queue system simulating AWS SQS for background order processing
- **Validation**: Comprehensive input validation with detailed error messages
- **Exception Handling**: Global exception handling with structured error responses
- **Database Integration**: MySQL with Flyway migrations for schema management
- **RESTful API**: Clean REST endpoints following Spring Boot best practices

## Architecture

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   REST API      │    │   Service       │    │   Repository    │
│   Controllers   │───▶│   Layer         │───▶│   Layer         │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         │                       │                       │
         ▼                       ▼                       ▼
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   DTOs          │    │   Queue         │    │   MySQL         │
│   Validation    │    │   Processing    │    │   Database      │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

## Prerequisites

- Java 17+
- Maven 3.6+
- MySQL 8.0+
- MySQL Workbench (optional)

## Setup Instructions

### 1. Database Setup

#### Option A: Using MySQL Workbench
1. Open MySQL Workbench and connect to your local MySQL server
2. Create the database:
   ```sql
   CREATE DATABASE food_delivery_db;
   ```
3. Create a user (optional but recommended):
   ```sql
   CREATE USER 'food_user'@'localhost' IDENTIFIED BY 'password';
   GRANT ALL PRIVILEGES ON food_delivery_db.* TO 'food_user'@'localhost';
   FLUSH PRIVILEGES;
   ```

#### Option B: Using Command Line
```bash
mysql -u root -p
CREATE DATABASE food_delivery_db;
```

### 2. Application Configuration

Update `src/main/resources/application.properties` with your database credentials:

```properties
# Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/food_delivery_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=your_password
```

### 3. Build and Run

```bash
# Clone the repository
git clone <repository-url>
cd food-delivery-service

# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Documentation

### Base URL
```
http://localhost:8080/api/orders
```

### Endpoints

#### 1. Create Order
**POST** `/api/orders`

**Request Body:**
```json
{
  "customerName": "John Doe",
  "items": ["Margherita Pizza", "Caesar Salad", "Coca Cola"],
  "totalAmount": 25.99
}
```

**Response:**
```json
{
  "id": 1,
  "customerName": "John Doe",
  "items": ["Margherita Pizza", "Caesar Salad", "Coca Cola"],
  "totalAmount": 25.99,
  "orderTime": "2024-01-15T10:30:00",
  "status": "PENDING",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": null
}
```

#### 2. Get All Orders (with Pagination)
**GET** `/api/orders?page=0&size=10&sortBy=createdAt&sortDir=desc`

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "customerName": "John Doe",
      "items": ["Margherita Pizza", "Caesar Salad"],
      "totalAmount": 25.99,
      "orderTime": "2024-01-15T10:30:00",
      "status": "PROCESSED",
      "createdAt": "2024-01-15T10:30:00",
      "updatedAt": "2024-01-15T10:32:15"
    }
  ],
  "page": 0,
  "size": 10,
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

#### 3. Get Order by ID
**GET** `/api/orders/{id}`

**Response:**
```json
{
  "id": 1,
  "customerName": "John Doe",
  "items": ["Margherita Pizza", "Caesar Salad"],
  "totalAmount": 25.99,
  "orderTime": "2024-01-15T10:30:00",
  "status": "PROCESSED",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:32:15"
}
```

#### 4. Get Orders by Customer Name
**GET** `/api/orders/customer/{customerName}?page=0&size=10`

#### 5. Get Orders by Status
**GET** `/api/orders/status/{status}?page=0&size=10`

**Status values:** `PENDING`, `PROCESSING`, `PROCESSED`, `CANCELLED`, `DELIVERED`

#### 6. Update Order Status
**PUT** `/api/orders/{id}/status`

**Request Body:**
```json
{
  "status": "PROCESSED"
}
```

#### 7. Get Order Statistics
**GET** `/api/orders/statistics`

**Response:**
```json
{
  "totalOrders": 100,
  "pendingOrders": 15,
  "processedOrders": 70,
  "cancelledOrders": 5,
  "deliveredOrders": 10
}
```

#### 8. Get Queue Status
**GET** `/api/orders/queue/status`

**Response:**
```json
{
  "queueSize": 5,
  "processing": true,
  "isEmpty": false
}
```

#### 9. Manually Process Pending Orders
**POST** `/api/orders/queue/process`

**Response:**
```json
"Processing triggered for all pending orders"
```

## Async Processing

The application includes an in-memory queue system that simulates AWS SQS:

- **Automatic Processing**: Orders are automatically processed every 5 seconds
- **Background Consumer**: Updates order status from `PENDING` to `PROCESSED`
- **Manual Trigger**: Can manually trigger processing via API endpoint
- **Queue Monitoring**: Monitor queue status and size

## Database Schema

### Orders Table
```sql
CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_name VARCHAR(255) NOT NULL,
    total_amount DOUBLE NOT NULL,
    order_time DATETIME NOT NULL,
    status ENUM('PENDING', 'PROCESSING', 'PROCESSED', 'CANCELLED', 'DELIVERED') NOT NULL DEFAULT 'PENDING',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP
);
```

### Order Items Table
```sql
CREATE TABLE order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    item VARCHAR(500) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE
);
```

## Testing

### Sample Requests

#### Create a new order:
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Jane Smith",
    "items": ["Chicken Burger", "French Fries", "Milkshake"],
    "totalAmount": 18.50
  }'
```

#### Get all orders:
```bash
curl http://localhost:8080/api/orders?page=0&size=5
```

#### Update order status:
```bash
curl -X PUT http://localhost:8080/api/orders/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "PROCESSED"}'
```

### Test the in-memory queue (SQS simulation)

1. Create a new order (this enqueues the order for background processing):
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Queue Tester",
    "items": ["Item A", "Item B"],
    "totalAmount": 12.34
  }'
```

2. Check queue status:
```bash
curl http://localhost:8080/api/orders/queue/status
```

3. Manually trigger processing (optional; background consumer also processes automatically on a schedule):
```bash
curl -X POST http://localhost:8080/api/orders/queue/process
```

4. Verify the order status changed to PROCESSED (replace {id} with the created order id):
```bash
curl http://localhost:8080/api/orders/{id}
```

Notes:
- Orders are enqueued at creation time and processed by a background consumer.
- Manual trigger is provided to expedite processing during testing.

## Error Handling

The API returns structured error responses:

### Validation Error (400)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2024-01-15T10:30:00",
  "errors": {
    "customerName": "Customer name is required",
    "totalAmount": "Total amount must be positive"
  }
}
```

### Not Found Error (404)
```json
{
  "status": 404,
  "message": "Order not found with id: 999",
  "timestamp": "2024-01-15T10:30:00",
  "path": "uri=/api/orders/999"
}
```

## Monitoring

The application includes Spring Boot Actuator endpoints:

- **Health Check**: `http://localhost:8080/actuator/health`
- **Metrics**: `http://localhost:8080/actuator/metrics`
- **Info**: `http://localhost:8080/actuator/info`

## Project Structure

```
src/
├── main/
│   ├── java/com/fooddelivery/
│   │   ├── config/           # Configuration classes
│   │   ├── controller/        # REST controllers
│   │   ├── dto/              # Data Transfer Objects
│   │   ├── entity/           # JPA entities
│   │   ├── exception/        # Exception handling
│   │   ├── queue/            # Queue processing
│   │   ├── repository/       # Data repositories
│   │   └── service/          # Business logic
│   └── resources/
│       ├── db/migration/     # Flyway migrations
│       └── application.properties
└── test/                     # Test classes
```

## Configuration

### Environment Profiles

- **Default**: Uses `application.properties`
- **Development**: Uses `application-dev.properties`
- **Production**: Uses `application-prod.properties`

### Key Configuration Properties

```properties
# Server
server.port=8080

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/food_delivery_db
spring.datasource.username=root
spring.datasource.password=password

# JPA
spring.jpa.hibernate.ddl-auto=validate
spring.jpa.show-sql=true

# Flyway
spring.flyway.enabled=true
spring.flyway.locations=classpath:db/migration

# Async Processing
spring.task.execution.pool.core-size=5
spring.task.execution.pool.max-size=10
```

## Deployment

### Docker (Optional)
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/food-delivery-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Production Considerations
- Use environment variables for database credentials
- Configure proper connection pooling
- Set up monitoring and logging
- Use HTTPS in production
- Configure proper CORS policies

## License

This project is licensed under the MIT License.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## Support

For support and questions, please open an issue in the repository.
