#!/bin/bash

echo "Testing Taskly Authentication Integration"
echo "----------------------------------------"
echo "This script will help you test the integration between the main API and auth-service."
echo ""

# Setup environment variables
export DB_URL=jdbc:postgresql://localhost:5432/taskly
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
export HIBERNATE_DDL_AUTO=update
export HIBERNATE_DIALECT=org.hibernate.dialect.PostgreSQLDialect
export JWT_SIGNING_KEY=your-jwt-secret-key-must-be-at-least-32-characters-long
export JWT_TOKEN_VALIDITY=86400000

# Instructions for manual testing
echo "Manual Testing Instructions:"
echo "1. Start your PostgreSQL database service"
echo "2. In one terminal, run the auth-service:"
echo "   cd auth-service && mvn spring-boot:run"
echo ""
echo "3. In another terminal, run the main API:"
echo "   cd api && mvn spring-boot:run"
echo ""
echo "4. Test registration API (after both services are running):"
echo "   curl -X POST -H \"Content-Type: application/json\" -d '{\"email\":\"user@example.com\",\"password\":\"password123\",\"firstName\":\"John\",\"lastName\":\"Doe\"}' http://localhost:8080/api/auth/register"
echo ""
echo "5. Test login API:"
echo "   curl -X POST -H \"Content-Type: application/json\" -d '{\"email\":\"user@example.com\",\"password\":\"password123\"}' http://localhost:8080/api/auth/login"
echo ""
echo "The main API should forward these requests to the auth-service and return the results." 