# Transactional Email & Notification Service

## Overview
This service decouples email sending from the main application flow using RabbitMQ, providing asynchronous, reliable email delivery with full audit logging.

## Architecture
```mermaid
graph LR
    A[Client] -->|POST /api/email/send| B[EmailController]
    B --> C[EmailProducer]
    C -->|Publish Message| D[RabbitMQ Queue]
    D -->|Consume Message| E[EmailConsumer]
    E --> F[EmailService]
    F --> G[Thymeleaf Template Engine]
    F --> H[EmailSender]
    F --> I[PostgreSQL]
    I -->|Store EmailLog| J[Audit Trail]
```

## Components

### API Layer (Producer)
- **EmailController**: REST endpoint at `POST /api/email/send`
- **EmailRequest**: DTO with validation for recipient, subject, template name, and variables
- **EmailProducer**: Publishes messages to RabbitMQ and logs initial PENDING status

### Message Queue
- **RabbitMQConfig**: Configures queue, exchange, routing key, and JSON message converter
- Queue: `email.queue`
- Exchange: `email.exchange` (TopicExchange)
- Routing Key: `email.routing.key`

### Worker Layer (Consumer)
- **EmailConsumer**: Listens to `email.queue` using `@RabbitListener`
- **EmailService**: Orchestrates template rendering, email sending, and status updates

### Email Sending
- **EmailSender**: Interface for email sending implementations
- **ConsoleEmailSender**: Logs emails to console (for development/testing)
- **welcome.html**: Sample Thymeleaf template

### Persistence
- **EmailLog**: Entity tracking email status (PENDING, SENT, FAILED)
- **EmailLogRepository**: JPA repository for audit trail

## Testing

### Integration Tests
Comprehensive integration tests using Testcontainers:
- **EmailServiceIntegrationTest**: Tests complete flow from API to database
- **TestcontainersConfiguration**: Configures PostgreSQL and RabbitMQ containers

**Test Results**: ✅ All tests passed successfully

## Getting Started

### Prerequisites
- Docker and Docker Compose installed
- Java 17+

### Running the Application

1. **Start Infrastructure**:
   ```bash
   docker-compose up -d
   ```

2. **Run Application**:
   ```bash
   ./mvnw spring-boot:run
   # On Windows:
   .\mvnw.cmd spring-boot:run
   ```

3. **Send Test Email**:
   ```bash
   curl -X POST http://localhost:8080/api/email/send \
     -H "Content-Type: application/json" \
     -d '{"to": "test@example.com", "subject": "Welcome!", "templateName": "welcome", "variables": {"name": "John Doe"}}'
   ```

4. **Expected Response**:
   ```
   Email request received and queued successfully.
   ```

5. **Check Application Logs**:
   ```
   Received email request for: test@example.com
   Message published to queue for: test@example.com
   Consumed message from queue: ...
   Processing email for: test@example.com
   --- SIMULATING EMAIL SEND ---
   To: test@example.com
   Subject: Welcome!
   Body: <h1>Welcome, John Doe!</h1>...
   --- EMAIL SENT SUCCESSFULLY ---
   ```

6. **Verify Database**:
   - Connect to PostgreSQL: `localhost:5432`
   - Database: `email_db`
   - Username: `postgres`
   - Password: `password`
   - Check `email_logs` table for SENT status

## Running Tests

```bash
./mvnw test
# On Windows:
.\mvnw.cmd test
```

## Key Features

✅ **Asynchronous Processing**: Email sending doesn't block the main request thread  
✅ **Reliable Messaging**: RabbitMQ ensures messages aren't lost  
✅ **Template Support**: Thymeleaf for dynamic email content  
✅ **Audit Trail**: Complete history of all email attempts in PostgreSQL  
✅ **Validation**: Input validation on email requests  
✅ **Error Handling**: Failed emails logged with error messages  
✅ **Testable**: Full integration test coverage with Testcontainers  

## Technology Stack

- **Spring Boot 3.5.8**
- **RabbitMQ** - Message broker
- **PostgreSQL** - Database
- **Thymeleaf** - Template engine
- **Lombok** - Boilerplate reduction
- **Testcontainers** - Integration testing
- **Docker** - Containerization

