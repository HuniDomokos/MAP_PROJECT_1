# Flight Management System

A Spring Boot web application for managing airplanes, notice boards, passengers, flights, tickets, luggage, staff members, and flight assignments. The application uses Thymeleaf for server-side rendering, Jakarta Bean Validation for input checks, business rules in the services, and three interchangeable storage modes (`memory`, `file`, and `mysql`) selected with Spring profiles.

## Tech Stack

- **Java** 17+ & **Spring Boot** 4.1 (Web, Thymeleaf, Validation, Data JPA)
- **Storage:** In-Memory, JSON files (Jackson), MySQL (Spring Data JPA / Hibernate)
- **Build Tool:** Maven (`./mvnw`, on Windows `.\mvnw.cmd`)

## Domain Entities

- **Airplane** (`number`, `capacity`) — unique airplane number
- **NoticeBoard** (`date`) — unique date
- **Passenger** (`name`, `currency`, `email`) — unique email
- **Flight** (`name`, `airplane`, `noticeBoard`, `departureTime`) — the departure date must match the notice board's date
- **Ticket** (`passenger`, `flight`, `seatNumber`, `price`) — unique seat per flight, flight capacity and seat number (leading digits) must not exceed the airplane capacity
- **Luggage** (`ticket`, `status`: `CHECKED_IN` -> `LOADED` -> `DELIVERED`) — status can only move forward
- **Staff** (`AirlineEmployee` with `role`; `AirportEmployee` with `designation` and `department`)
- **FlightAssignment** (`flight`, `staff`) — a staff member can be assigned to a flight only once

Relations: Airplane 1-n Flight, NoticeBoard 1-n Flight, Flight 1-n Ticket, Passenger 1-n Ticket, Ticket 1-n Luggage, Flight 1-n FlightAssignment, Staff 1-n FlightAssignment. In MySQL these are real foreign keys.

## Storage Modes (Spring Profiles)

| Profile | Where the data lives | Behavior |
| :--- | :--- | :--- |
| `memory` | RAM (`InMemoryRepository`) | Starts with the seed data every time, nothing is saved |
| `file` | `src/main/resources/data/*.json` (`InFileRepository`) | Changes are saved to the JSON files and kept across restarts |
| `mysql` | MySQL via Spring Data JPA (`JpaCrudRepository`) | Changes are saved in the database and kept across restarts |

`file` and `memory` do not need MySQL (the datasource is switched off in these profiles). No data is transferred between the modes. The services and templates are the same in all three; only the repository implementation changes.

### How the mode is chosen

- **Start-up window:** when the application is started without a profile, a small window asks for **File**, **Memory** or **MySQL**. Closing the window quits.
- **Command line / IntelliJ:** if a profile is given (`--spring.profiles.active=...`), the window is skipped.
- Without a window (headless) and without a profile, `file` is used.

### Initial data

At least 10 related records per entity are created at the first start:
- `memory`: on every start, by `DataSeeder` (through the services, so all rules are checked and ids are UUIDs).
- `mysql`: by `DataSeeder`, only when the database is empty. To get the data again, drop the database (`DROP DATABASE flight_management;`) and start again.
- `file`: the JSON files in `src/main/resources/data` are the initial data. Use `git checkout -- src/main/resources/data` (with the application stopped) to get them back after trying things out.

The data also contains cases for showing the rules: a flight on a 2-seat airplane that is already full, flights that have already departed (with tickets, luggage and staff), and records without any connections that can be deleted.

## Validation and Errors

- **Field validation** (`@NotBlank`, `@NotNull`, `@Size`, `@Email`, `@Positive`) is shown next to the field in the create and edit forms; the entered values are kept.
- **Business rules** (duplicates, capacity, seat taken, status order, ...) that are checked in the forms appear next to the field; rules checked in the services appear as a red message at the top of the page.
- No stack trace or Whitelabel page is shown: `GlobalExceptionHandler` turns errors into a message and sends the user back to the page, and `error.html` is the fallback page.

### Deleting connected records

A connection blocks the deletion only as long as it is still relevant, i.e. while a flight has not departed yet. Connections to flights that have already departed are deleted together with the record.

| Deleting a... | is refused when | otherwise also deletes |
| :--- | :--- | :--- |
| Flight | it has not departed and has tickets or staff assignments | its tickets (with luggage) and assignments |
| Passenger | one of the tickets is for a flight that has not departed | the tickets and their luggage |
| Airplane / Notice board | one of its flights has not departed | its departed flights and everything on them |
| Staff member | one of the assignments is for a flight that has not departed | the assignments |
| Luggage | it is `LOADED` and the flight has not departed | — |

Flights in the past cannot be created, and a flight that has not departed cannot be moved into the past.

## Prerequisites

- JDK 17 or newer
- Maven (or the included wrapper)
- Port `8080` available
- **For `mysql` only:** MySQL (or MariaDB, e.g. from XAMPP) running on `localhost:3306`

## MySQL Setup

1. Start MySQL on port `3306` (in XAMPP: *Start* next to MySQL).
2. The database `flight_management` and its tables (with foreign keys) are created automatically at the first start (`createDatabaseIfNotExist=true`, `ddl-auto=update`).
3. The connection settings are in `src/main/resources/application-mysql.properties`: user `root`, **empty password** (the XAMPP default). If your MySQL has a password, pass it without changing the file (see below).

## How to Run

### From IntelliJ
Run `FlightManagementSystemApplication` and pick the mode in the window.

### From the command line
```bash
# in-memory
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=memory"

# JSON files
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=file"

# MySQL
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=mysql"

# MySQL with a password
./mvnw spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=mysql --spring.datasource.password=YOUR_PASSWORD"
```
On Windows use `.\mvnw.cmd` instead of `./mvnw`.

Once started, open **http://localhost:8080** in your browser.

## Project Structure

- `controller/` — web controllers, `GlobalExceptionHandler`
- `service/` — business rules (one class per entity)
- `model/` — domain classes with validation annotations
- `repository/` — `CrudRepository` interface, in-memory and file implementations, profile configs
- `jpa/` — JPA entities, Spring Data repositories, `JpaCrudRepository`, MySQL config
- `seed/` — `DataSeeder`
- `templates/` — Thymeleaf pages (one folder per entity)
