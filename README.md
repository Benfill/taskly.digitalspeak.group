# Taskly Application

## Architecture

The Taskly application consists of three main components:

1. **API Service** - The main application handling task management
2. **Auth Service** - A separate authentication service handling user authentication and authorization
3. **PostgreSQL Database** - Shared database for both services

## Requirements

- Docker
- Docker Compose

## Running the Application

1. Clone the repository:
   ```
   git clone https://github.com/benfill/taskly.digitalspeak.group.git
   cd taskly.digitalspeak.group
   ```

2. Start the application using Docker Compose:
   ```
   docker-compose up -d
   ```

3. The services will be available at:
   - Main API: http://localhost:8080
   - Auth Service: http://localhost:8081

## API Endpoints

### Authentication

- **Register**: `POST /api/auth/register`
  ```json
  {
    "email": "user@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe"
  }
  ```

- **Login**: `POST /api/auth/login`
  ```json
  {
    "email": "user@example.com",
    "password": "password123"
  }
  ```

## Development

### Building Individual Services

To build the API service:
```
cd api
mvn clean install
```

To build the Auth service:
```
cd auth-service
mvn clean install
```

## Troubleshooting

If you encounter issues with the auth service, check the logs:
```
docker-compose logs auth-service
```

For database issues:
```
docker-compose logs postgres
``` 