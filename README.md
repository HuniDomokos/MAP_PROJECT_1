# Flight Management System

A Spring Boot web application for managing airplanes, notice boards, passengers, flights, tickets, luggage, staff members, and flight assignments. The application uses Thymeleaf for server-side rendering, Jakarta Bean Validation for input and business rule checks, and supports three interchangeable persistence profiles (`memory`, `file`, and `mysql`).

## Tech Stack

- **Java** 21+ & **Spring Boot** (Web, Thymeleaf, Validation, Data JPA)
- **Database / Persistence:** In-Memory (`HashMap`), JSON File Storage (Jackson), MySQL 8.0+ (Spring Data JPA / Hibernate)
- **Build Tool:** Maven (`./mvnw`)

## Domain Entities

- **Airplane** (`number`, `capacity`) — unique airplane number enforced
- **NoticeBoard** (`date`) — unique date enforced
- **Passenger** (`name`, `currency`, `email`) — unique email enforced
- **Flight** (`name`, `airplaneId`, `noticeBoardId`, `departureTime`)
- **Ticket** (`passengerId`, `flightId`, `seatNumber`, `price`) — unique seat per flight and airplane capacity enforced
- **Luggage** (`ticketId`, `status`: `CHECKED_IN` -> `LOADED` -> `DELIVERED`)
- **Staff** (`AirlineEmployee` with `role`; `AirportEmployee` with `designation` and `department`)
- **FlightAssignment** (`flightId`, `staffId`) — duplicate staff assignment per flight prevented

## Persistence Profiles

The active storage backend is controlled via Spring Profiles:

| Profile | Description | Persistence Behavior |
| :--- | :--- | :--- |
| `memory` | Stores entities in RAM (`InMemoryRepository`) | Resets to seed data on every restart |
| `file` | Stores entities in `src/main/resources/data/*.json` (`InFileRepository`) | Persists changes across restarts in JSON files |
| `mysql` | Stores entities in a MySQL database via Spring Data JPA (`JpaCrudRepository`) | Persists changes in relational tables across restarts |

## Prerequisites

- JDK 21 or newer
- Maven (or use the included `./mvnw` wrapper)
- Port `8080` available
- **For `mysql` profile only:** MySQL 8.0+ running locally on `localhost:3306` (e.g., via native MySQL Server or XAMPP)

## MySQL Setup

1. Start your local MySQL server on port `3306`.
2. Ensure the database exists (or let Hibernate/JDBC create it automatically if `createDatabaseIfNotExist=true` is configured in `src/main/resources/application-mysql.properties`):
   ```sql
   CREATE DATABASE IF NOT EXISTS flight_management;
   ```
3. Check `src/main/resources/application-mysql.properties` for the default datasource URL, username, and password. You can override credentials locally via command-line arguments or IntelliJ Run Configurations without modifying shared property files.

## How to Run

### 1. In-Memory Mode (`memory`)
```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=memory"
```

### 2. JSON File Mode (`file`)
```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=file"
```

### 3. MySQL Mode (`mysql`)
Using the defaults in `application-mysql.properties`:
```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=mysql"
```

Overriding the local MySQL password via CLI:
```bash
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=mysql --spring.datasource.password=YOUR_PASSWORD"
```

Once started, open **http://localhost:8080** in your browser.