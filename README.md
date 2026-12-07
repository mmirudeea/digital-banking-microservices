# Digital Banking System - Microservices Implementation

Built with Spring Boot 3 (Java 17), PostgreSQL, RabbitMQ, Docker Compose, and GitHub Actions CI/CD.

## Services
- account-service (port 8081): Customer management, SAVINGS/CHECKING accounts (Factory Method), balances, account status.
- transaction-service (port 8082): Fund transfers (Strategy & State patterns), transaction history, admin monitoring, RabbitMQ publisher.
- notification-service (port 8083): RabbitMQ consumer for transaction events, REST endpoint for notification verification.
- rabbitmq (ports 5672 / 15672): Message broker (Management UI at http://localhost:15672, login guest/guest).

## How to Run
1. Build and start all services from the project root:
   docker compose up --build
2. Verify health endpoints:
   - http://localhost:8081/actuator/health
   - http://localhost:8082/actuator/health
   - http://localhost:8083/actuator/health
3. Stop and clean up:
   docker compose down -v

## Testing with Postman
Import postman_collection.json into Postman and run requests 1 through 11 in order.
