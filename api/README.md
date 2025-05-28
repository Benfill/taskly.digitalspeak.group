# Taskly API Service

## Overview

The Taskly API Service is the main backend application that handles workspace management, task operations, and dynamic configurations. It serves as the core business logic layer for the Taskly workspace management platform (ClickUp clone).

## Features

- **Workspace Management:** Create, update, and manage workspaces
- **Dynamic Task Management:** Flexible task creation with custom attributes
- **Dynamic Status System:** Configurable task statuses per workspace
- **Custom Task Types:** Define different task types with specific attributes
- **Task Tracking:** Advanced task tracking and progress monitoring
- **User & Role Management:** Integration with auth service for user management
- **Space & Folder Organization:** Hierarchical task organization
- **Custom Fields:** Dynamic task attributes and custom field definitions
- **Time Tracking:** Built-in time tracking capabilities
- **Comments & Notifications:** Task collaboration features

## Prerequisites

- Java 11 or higher
- Maven 3.6+
- PostgreSQL database
- Taskly Auth Service (running on port 8081)

## Getting Started

### 1. Database Setup

The API service uses PostgreSQL as the main database. Ensure PostgreSQL is running and create the main database.

### 2. Configuration

Configure the application properties in `src/main/resources/application.yml`:

```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/taskly_main
    username: your_username
    password: your_password
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: true
    properties:
      hibernate:
        format_sql: true

# Auth service configuration
auth:
  service:
    url: http://localhost:8081
    validate-endpoint: /api/auth/validate

# CORS configuration
cors:
  allowed-origins: http://localhost:3000
  allowed-methods: GET,POST,PUT,DELETE,OPTIONS
  allowed-headers: "*"
```

### 3. Build and Run

⚠️ **Important:** Start the Auth Service first before running the API service.

```bash
# Navigate to the api directory
cd api

# Clean and install dependencies
mvn clean install

# Run the application
mvn spring-boot:run
```

### 4. Verify Installation

The API service will be available at: `http://localhost:8080`

Check the health endpoint: `GET http://localhost:8080/actuator/health`

## Pre-seeded Data

The application comes with pre-seeded data including:

### Default Admin User
- **Email:** `admin@gmail.com`
- **Password:** `password`
- **Roles:** `ADMIN`, `USER`

### Default Entities
- Sample workspaces
- Default task statuses (TO DO, IN PROGRESS, DONE, CANCELLED)
- Sample task types
- Custom field definitions
- Sample spaces and folders
- Demo tasks with various attributes

## API Endpoints

### Authentication
All endpoints require valid JWT token from the auth service.

```http
Authorization: Bearer <jwt-token>
```

### Workspaces

#### Get All Workspaces
```http
GET /api/workspaces
```

#### Get Workspace by ID
```http
GET /api/workspaces/{id}
```

#### Create Workspace
```http
POST /api/workspaces
Content-Type: application/json

{
  "name": "My Workspace",
  "description": "Workspace description"
}
```

#### Update Workspace
```http
PUT /api/workspaces/{id}
Content-Type: application/json

{
  "name": "Updated Workspace",
  "description": "Updated description"
}
```

#### Delete Workspace
```http
DELETE /api/workspaces/{id}
```

### Spaces

#### Get Spaces by Workspace
```http
GET /api/spaces/workspace/{workspaceId}
```

#### Create Space
```http
POST /api/spaces
Content-Type: application/json

{
  "name": "Development",
  "workspaceId": 1,
  "description": "Development tasks"
}
```

### Task Lists

#### Get Task Lists
```http
GET /api/task-lists
```

#### Create Task List
```http
POST /api/task-lists
Content-Type: application/json

{
  "name": "Sprint Backlog",
  "folderId": 1
}
```

#### Update Task List
```http
PUT /api/task-lists/{id}
Content-Type: application/json

{
  "name": "Updated Task List"
}
```

#### Delete Task List
```http
DELETE /api/task-lists/{id}
```

#### Get Task Lists by Folder
```http
GET /api/task-lists/folder/{folderId}
```

#### Get Task Lists by Space
```http
GET /api/task-lists/space/{spaceId}
```

### Tasks

#### Get Tasks
```http
GET /api/tasks
```

#### Get Task by ID
```http
GET /api/tasks/{id}
```

#### Create Task
```http
POST /api/tasks
Content-Type: application/json

{
  "name": "Implement user authentication",
  "description": "Add JWT-based authentication system",
  "priority": "HIGH",
  "statusId": 1,
  "taskListId": 1,
  "assigneeId": 2,
  "dueDate": "2024-12-31T23:59:59",
  "estimatedHours": 8,
  "customFields": {
    "story_points": 5,
    "epic": "Authentication Epic"
  }
}
```

#### Update Task
```http
PUT /api/tasks/{id}
Content-Type: application/json

{
  "name": "Updated task name",
  "description": "Updated description",
  "statusId": 2,
  "priority": "MEDIUM"
}
```

#### Delete Task
```http
DELETE /api/tasks/{id}
```

### Task Status Management

#### Get Statuses
```http
GET /api/statuses
```

#### Create Custom Status
```http
POST /api/statuses
Content-Type: application/json

{
  "name": "In Review",
  "color": "#FFA500",
  "workspaceId": 1
}
```

### Task Types

#### Get Task Types
```http
GET /api/task-types
```

#### Create Task Type
```http
POST /api/task-types
Content-Type: application/json

{
  "name": "Bug",
  "icon": "bug-icon",
  "color": "#FF0000",
  "workspaceId": 1
}
```

### Custom Fields

#### Get Custom Fields
```http
GET /api/custom-fields
```

#### Create Custom Field
```http
POST /api/custom-fields
Content-Type: application/json

{
  "name": "Story Points",
  "type": "NUMBER",
  "required": false,
  "workspaceId": 1,
  "options": []
}
```

### Time Tracking

#### Create Time Entry
```http
POST /api/time-tracking
Content-Type: application/json

{
  "taskId": 1,
  "userId": 1,
  "hours": 2.5,
  "description": "Working on authentication logic",
  "date": "2024-01-15"
}
```

#### Get Time Entries
```http
GET /api/time-tracking/task/{taskId}
```

## Project Structure

```
api/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── group/digitalspeak/taskly/
│   │   │       ├── config/           # Configuration classes
│   │   │       ├── controller/       # REST controllers
│   │   │       ├── dto/              # Data transfer objects
│   │   │       │   ├── auth/         # Auth-related DTOs
│   │   │       │   ├── request/      # Request DTOs
│   │   │       │   └── response/     # Response DTOs
│   │   │       ├── exception/        # Custom exceptions
│   │   │       ├── mapper/           # Entity-DTO mappers
│   │   │       ├── model/            # Entity models
│   │   │       │   └── entity/       # JPA entities
│   │   │       ├── repository/       # JPA repositories
│   │   │       ├── security/         # Security configuration
│   │   │       ├── service/          # Business logic services
│   │   │       │   └── impl/         # Service implementations
│   │   │       └── utils/            # Utility classes
│   │   └── resources/
│   │       ├── application.yml       # Configuration
│   │       └── data.sql             # Initial data seeding
│   └── test/                        # Unit and integration tests
├── Dockerfile
└── pom.xml
```

## Key Features Explained

### Dynamic Status System
- Workspaces can define custom task statuses
- Default statuses: TO DO, IN PROGRESS, DONE, CANCELLED
- Support for custom colors and workflow rules

### Custom Task Attributes
- Define custom fields per workspace
- Support for various field types: TEXT, NUMBER, DATE, DROPDOWN, etc.
- Dynamic task creation with flexible attributes

### Hierarchical Organization
- **Workspace** → **Space** → **Folder** → **Task List** → **Task**
- Flexible organization structure
- Permission management at each level

### Inter-Service Communication
- RestTemplate integration with Auth Service
- Token validation for each request
- User synchronization between services

## Development

### Running Tests

```bash
# Run all tests
mvn test

# Run integration tests
mvn test -Dtest=**/*IntegrationTest

# Run with coverage
mvn clean test jacoco:report
```

### Database Migrations

The application uses Hibernate with `ddl-auto: update` for development. For production, consider using Flyway or Liquibase for proper database migrations.

### Adding New Features

1. Create entity models in `model/entity/`
2. Add repository interfaces in `repository/`
3. Implement service layer in `service/` and `service/impl/`
4. Create DTOs in appropriate `dto/` subdirectories
5. Add controllers in `controller/`
6. Write tests for all layers

## Troubleshooting

### Common Issues

1. **Auth Service Connection Failed**
   - Ensure auth service is running on port 8081
   - Check network connectivity between services
   - Verify auth service URL configuration

2. **Database Connection Issues**
   - Verify PostgreSQL is running
   - Check database credentials and URL
   - Ensure database exists and user has proper permissions

3. **Port 8080 already in use**
   - Change server port in `application.yml`
   - Kill existing process: `lsof -ti:8080 | xargs kill -9`

4. **CORS Issues**
   - Check CORS configuration in application properties
   - Verify allowed origins include your frontend URL

### Performance Optimization

- Enable database connection pooling
- Implement caching for frequently accessed data
- Use database indexing for search operations
- Optimize N+1 query problems with proper fetch strategies

## Environment Variables

For production deployment:

```bash
export DB_URL=jdbc:postgresql://prod-db:5432/taskly_main
export DB_USERNAME=prod_user
export DB_PASSWORD=prod_password
export AUTH_SERVICE_URL=http://auth-service:8081
export CORS_ALLOWED_ORIGINS=https://your-frontend-domain.com
```

## Contributing

1. Follow Spring Boot best practices
2. Write comprehensive tests
3. Use proper DTOs for API requests/responses
4. Implement proper error handling
5. Document new API endpoints
6. Follow RESTful conventions

## Support

For API service issues:
1. Check application logs
2. Verify auth service connectivity
3. Test endpoints with Postman
4. Review database state
5. Check configuration properties
