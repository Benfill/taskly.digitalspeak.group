# Taskly Auth Service

## Overview

The Taskly Auth Service is an independent authentication microservice that handles user authentication and authorization for the Taskly workspace management application. It communicates with the main API service via RestTemplate for inter-service communication.

## Features

- User registration and login
- JWT token generation and validation
- Password encryption and security
- User role management
- Independent database operations
- RESTful API endpoints for authentication

## Prerequisites

- Java 11 or higher
- Maven 3.6+
- PostgreSQL database
- Docker (optional, for containerized deployment)

## Getting Started

### 1. Database Setup

The auth service uses a PostgreSQL database. Ensure you have PostgreSQL running and create a database for the auth service.

### 2. Configuration

Configure the application properties in `src/main/resources/application.yml` or `application.properties`:

```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/taskly_auth
    username: your_username
    password: your_password
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true

jwt:
  secret: your-jwt-secret-key
  expiration: 86400000 # 24 hours
```

### 3. Build and Run

#### Using Maven

```bash
# Navigate to the auth-service directory
cd auth-service

# Clean and install dependencies
mvn clean install

# Run the application
mvn spring-boot:run
```

#### Using Docker

```bash
# Build the Docker image
docker build -t taskly-auth-service .

# Run the container
docker run -p 8081:8081 taskly-auth-service
```

### 4. Verify Installation

The auth service will be available at: `http://localhost:8081`

Check the health endpoint: `GET http://localhost:8081/actuator/health`

## API Endpoints

### Authentication

#### Register User
```http
POST /api/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123",
  "firstName": "John",
  "lastName": "Doe"
}
```

#### Login User
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "jwt-token-here",
  "type": "Bearer",
  "id": 1,
  "email": "user@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "roles": ["ROLE_USER"]
}
```

#### Validate Token
```http
POST /api/auth/validate
Authorization: Bearer jwt-token-here
```

### User Management

#### Get User Profile
```http
GET /api/auth/profile
Authorization: Bearer jwt-token-here
```

#### Update User Profile
```http
PUT /api/auth/profile
Authorization: Bearer jwt-token-here
Content-Type: application/json

{
  "firstName": "Updated Name",
  "lastName": "Updated Last Name"
}
```

## Default Admin Account

The service is pre-seeded with a default admin account:

- **Email:** `admin@gmail.com`
- **Password:** `password`
- **Roles:** `ADMIN`, `USER`

## Inter-Service Communication

The auth service communicates with the main API service using RestTemplate for:
- User validation
- Role synchronization
- Workspace member management

## Security Features

- **Password Encryption:** Uses BCrypt for secure password hashing
- **JWT Tokens:** Stateless authentication with configurable expiration
- **Role-Based Access:** Supports multiple user roles (USER, ADMIN)
- **CORS Configuration:** Configured for cross-origin requests from the web client

## Development

### Project Structure

```
auth-service/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/service/auth/
│   │   │       ├── config/          # Security and JWT configuration
│   │   │       ├── controller/      # REST controllers
│   │   │       ├── dto/             # Data transfer objects
│   │   │       ├── model/           # Entity models
│   │   │       ├── repository/      # JPA repositories
│   │   │       ├── security/        # JWT utilities and filters
│   │   │       └── service/         # Business logic services
│   │   └── resources/
│   │       ├── application.yml      # Configuration
│   │       └── data.sql            # Initial data seeding
│   └── test/                       # Unit and integration tests
├── Dockerfile
└── pom.xml
```

### Running Tests

```bash
# Run all tests
mvn test

# Run integration tests
mvn test -Dtest=**/*IntegrationTest

# Run with coverage
mvn clean test jacoco:report
```

## Troubleshooting

### Common Issues

1. **Port 8081 already in use**
   - Change the port in `application.yml`
   - Kill the process using port 8081: `lsof -ti:8081 | xargs kill -9`

2. **Database connection issues**
   - Verify PostgreSQL is running
   - Check database credentials and URL
   - Ensure the database exists

3. **JWT token validation fails**
   - Verify the JWT secret matches between services
   - Check token expiration time
   - Ensure proper Authorization header format

### Logs

Check application logs for debugging:

```bash
# If running with Maven
tail -f logs/auth-service.log

# If running with Docker
docker logs taskly-auth-service
```

## Environment Variables

For production deployment, use environment variables:

```bash
export DB_URL=jdbc:postgresql://prod-db:5432/taskly_auth
export DB_USERNAME=prod_user
export DB_PASSWORD=prod_password
export JWT_SECRET=your-production-jwt-secret
export JWT_EXPIRATION=86400000
```

## Contributing

1. Follow Java coding standards
2. Write unit tests for new features
3. Update API documentation
4. Ensure proper error handling
5. Test inter-service communication

## Support

For issues related to the auth service:
1. Check the troubleshooting section
2. Review application logs
3. Verify database connectivity
4. Test API endpoints with Postman or curl