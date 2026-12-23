# Movie-Ticket-Booking-System
Backend Movie Ticket Booking System built with Java, Spring Boot, Spring Data JPA, and MySQL. Features include REST APIs, seat reservations, transactional booking, pessimistic locking, and unit testing.

## Run locally

Requirements: Java 25, MySQL 8+, and a MySQL user with permission to create the `Bookmyshow` database and its tables.

Create the schema:

```bash
mysql -u root -p < sql/catalogue.sql
```

The default connection is configured in `src/main/resources/application.properties`. If your local MySQL credentials differ, export `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` before starting the application.

The application requires a Base64-encoded JWT signing key of at least 32 bytes. Generate a development key in your shell (do not commit or share it):

```bash
export BMS_JWT_SECRET_BASE64="$(openssl rand -base64 32)"
```

Start the API and web UI:

```bash
./mvnw spring-boot:run
```

Open the UI at <http://localhost:8080/cinema/index.html>. To run the tests, keep the MySQL schema and JWT key available in the environment, then run:

```bash
./mvnw test
```
