# BooknPlay - Sports Turf Booking System

A microservices-based platform for booking sports turfs with role-based access control, real-time notifications, and advanced booking management.

## Architecture

- **Eureka Server**: Service discovery (Port 8761)
- **API Gateway**: Spring Cloud Gateway with JWT validation and rate limiting (Port 8080)
- **Auth Service**: User registration, login, RBAC (Port 8081)
- **Turf Service**: Turf onboarding and management (Port 8082)
- **Booking Service**: Booking management with concurrency control (Port 8083)
- **Payment Service**: Payment processing with multiple gateways (Port 8084)
- **Notification Service**: Async notifications (Port 8085)
- **Reporting Service**: EOD financial reports (Port 8086)

## Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.0+ (installed locally)
- Kafka (for messaging)
- Redis (optional, for caching)

## Database Setup

1. Create the database:
   ```sql
   CREATE DATABASE booknplay_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

2. Run the schema:
   ```bash
   mysql -u root -p booknplay_db < database/schema.sql
   ```

## Setup

1. Start Kafka (if not running)

2. Start services in order:
   - Eureka Server (Port 8761)
   - API Gateway (Port 8080)
   - Auth Service (Port 8081)
   - Other services

## Features

- Role-based access control (USER, OWNER, ADMIN)
- Turf onboarding with admin approval
- Concurrent booking prevention
- Parallelized turf search
- Rate limiting for peak hours
- Multiple payment gateway support
- Asynchronous notifications
- Daily financial reporting

## Configuration

All services use `.properties` files for configuration. Update database credentials and Kafka settings in each service's `application.properties` file.

