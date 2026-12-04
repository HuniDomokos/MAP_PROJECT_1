CREATE TABLE IF NOT EXISTS airplanes (
                                         id VARCHAR(36) PRIMARY KEY,
    number INT NOT NULL,
    capacity INT NOT NULL
    );

CREATE TABLE IF NOT EXISTS notice_boards (
                                             id VARCHAR(36) PRIMARY KEY,
    board_date DATE NOT NULL
    );

CREATE TABLE IF NOT EXISTS passengers (
                                          id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    currency VARCHAR(20) NOT NULL,
    email VARCHAR(255) NOT NULL
    );

CREATE TABLE IF NOT EXISTS flights (
                                       id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    notice_board_id VARCHAR(36) NOT NULL,
    airplane_id VARCHAR(36) NOT NULL,
    departure_time DATETIME NOT NULL,
    FOREIGN KEY (notice_board_id) REFERENCES notice_boards(id),
    FOREIGN KEY (airplane_id) REFERENCES airplanes(id)
    );

CREATE TABLE IF NOT EXISTS tickets (
                                       id VARCHAR(36) PRIMARY KEY,
    passenger_id VARCHAR(36) NOT NULL,
    flight_id VARCHAR(36) NOT NULL,
    price DOUBLE NOT NULL,
    seat_number VARCHAR(20) NOT NULL,
    FOREIGN KEY (passenger_id) REFERENCES passengers(id),
    FOREIGN KEY (flight_id) REFERENCES flights(id)
    );

CREATE TABLE IF NOT EXISTS luggage (
                                       id VARCHAR(36) PRIMARY KEY,
    ticket_id VARCHAR(36) NOT NULL,
    status VARCHAR(50) NOT NULL,
    FOREIGN KEY (ticket_id) REFERENCES tickets(id)
    );

CREATE TABLE IF NOT EXISTS staff (
                                     id VARCHAR(36) PRIMARY KEY,
    staff_type VARCHAR(20) NOT NULL,
    name VARCHAR(255) NOT NULL,
    role VARCHAR(255),
    designation VARCHAR(255),
    department VARCHAR(255)
    );

CREATE TABLE IF NOT EXISTS flight_assignments (
                                                  id VARCHAR(36) PRIMARY KEY,
    flight_id VARCHAR(36) NOT NULL,
    staff_id VARCHAR(36) NOT NULL,
    FOREIGN KEY (flight_id) REFERENCES flights(id),
    FOREIGN KEY (staff_id) REFERENCES staff(id)
    );