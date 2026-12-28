# 🎬 BookMyShow – Movie Ticket Booking System

<p align="center">
  <strong>A Full-Stack Movie Ticket Booking Application built with Java and Spring Boot</strong>
</p>

<p align="center">
  <a href="https://bookmyshow-3g3e.onrender.com/cinema/index.html">
    🚀 <strong>LIVE DEMO</strong>
  </a>
  &nbsp; | &nbsp;
  <a href="https://github.com/rutikjagtap/BookMyShow">
    💻 <strong>SOURCE CODE</strong>
  </a>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-25-orange?logo=openjdk" alt="Java 25">
  <img src="https://img.shields.io/badge/Spring%20Boot-4.2.0-brightgreen?logo=springboot" alt="Spring Boot">
  <img src="https://img.shields.io/badge/MySQL-8%2B-blue?logo=mysql" alt="MySQL">
  <img src="https://img.shields.io/badge/Docker-Containerized-blue?logo=docker" alt="Docker">
  <img src="https://img.shields.io/badge/Deployment-Render-purple" alt="Render">
</p>

---

## 🌐 Live Application

**Try the deployed application:**

👉 https://bookmyshow-3g3e.onrender.com/cinema/index.html

The application is deployed using Docker on Render.

> **Note:** The free Render instance may spin down after inactivity, so the first request can take some time to respond. Some features that depend on external services may require additional service configuration.

---

## 📸 Application Screenshots

### Movie Discovery

Explore the movie discovery interface, featured movie banner, available movies, dates and city selection.

### Movie Booking Interface

Browse showtimes, explore seat layouts and proceed through the booking experience.

### AI Movie Assistant

Interact with the cinema chat assistant to get movie and show-related assistance.

> Screenshots can be added in the `docs/screenshots/` directory and embedded here as the project evolves.

---

## ✨ Features

### 🎥 Movie and Theatre Management
- Create and retrieve movie information.
- Manage theatre information.
- Schedule movie shows.
- Initialize theatre seat layouts.
- Retrieve available shows for a movie.

### 👤 Authentication and Customer Management
- Customer registration.
- User login with JWT authentication.
- Password hashing.
- Role-based authorization using Spring Security.
- Stateless authentication using JWT.

### 🎟️ Seat Reservation and Booking
- View seat layouts for scheduled shows.
- Place temporary seat holds.
- Confirm bookings.
- Cancel bookings.
- Retrieve booking history and booking details.
- Prevent conflicting seat reservations through pessimistic database locking.
- Maintain booking consistency using transactional operations.

### 🤖 AI Agent – BookMyShow Cinema Assistant

Implemented an AI-powered conversational agent using Spring AI, Ollama (Qwen3), and LangGraph4j.

**Key capabilities:**

- Understands natural-language movie-related questions.
- Uses LLM tool calling to decide when application data is required.
- Integrates Java business tools through Spring AI's `@Tool` annotation.
- Retrieves movie catalogue information through backend services.
- Maintains conversation history for contextual follow-up questions.
- Uses LangGraph4j to orchestrate model, tool execution and response generation.
- Provides an interactive chat interface directly on the movie discovery page.

**AI Architecture:**

`User → Qwen3 (Ollama) → LangGraph4j → Java Tools → Movie Service → AI Response`

**Technologies:** Spring AI, Ollama, Qwen3, LangGraph4j, Java, Spring Boot.
### ⚡ Caching and Event-Driven Integration
- Redis integration for movie catalogue caching.
- Apache Kafka integration for booking-confirmation events.
- Separate notification-service module using Kafka and Spring Mail.

---

## 🛠️ Technology Stack

| Category | Technologies |
|---|---|
| Programming Language | Java 25 |
| Backend Framework | Spring Boot 4.2.0 |
| ORM | Spring Data JPA, Hibernate |
| Database | MySQL |
| Security | Spring Security, JWT |
| Password Security | BCrypt password hashing |
| Caching | Redis |
| Messaging | Apache Kafka |
| AI Integration | Spring AI, Ollama |
| AI Workflow | LangGraph4j |
| Frontend | HTML, CSS, JavaScript |
| Build Tool | Maven |
| API Documentation | Springdoc OpenAPI |
| Containerization | Docker |
| Deployment | Render |
| Version Control | Git, GitHub |

---

## 🏗️ Application Architecture

```text
                  USER
                   |
                   v
          HTML / CSS / JavaScript
                   |
                   v
            Spring Boot API
                   |
        +----------+-----------+
        |          |           |
        v          v           v
   Controllers   Security    AI Chat
        |        JWT/OAuth2    |
        v                      v
     Services             LangGraph4j
        |                      |
        v                      v
   Repositories              Ollama
        |
        v
      MySQL
        |
        +------------------+
        |                  |
        v                  v
      Redis              Kafka
      Cache           Booking Events
                          |
                          v
                 Notification Service
                          |
                          v
                     Spring Mail
```

---

## 🧠 Important Technical Implementations

### 1. Concurrent Seat Booking

One of the important challenges in a movie ticket booking system is preventing multiple users from booking the same seat simultaneously.

This project uses:

- Database transactions.
- Pessimistic locking.
- Seat hold and booking workflows.
- Transactional booking confirmation.

These mechanisms help protect seat availability and maintain booking consistency under concurrent requests.

### 2. JWT-Based Authentication

The application implements stateless authentication using Spring Security and JWT.

- Authenticates users through the login API.
- Generates signed JWT tokens.
- Validates tokens on secured requests.
- Uses roles for authorization.
- Protects booking-related endpoints.

### 3. Redis Caching

Redis is integrated into the movie catalogue service to cache movie listing data.

The movie cache is invalidated when a movie is created, helping keep cached catalogue data consistent with database changes.

### 4. Kafka Event-Driven Notifications

After a booking transaction commits, the application publishes a booking-confirmation event to Kafka.

A separate notification-service module contains the Kafka consumer and email notification functionality using Spring Mail.

### 5. AI-Powered Cinema Chat

The cinema assistant uses Spring AI, Ollama and LangGraph4j to support conversational movie-related interactions and tool-based information retrieval.

---

## 🔌 REST API Endpoints

The backend exposes REST APIs under the `/bms` base path.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/bms/customer` | Register a customer |
| GET | `/bms/customer/{id}` | Retrieve customer details |
| POST | `/bms/auth/login` | Authenticate user |
| GET | `/bms/movies` | Retrieve movies |
| GET | `/bms/movies/{id}` | Retrieve movie details |
| POST | `/bms/movies` | Create a movie |
| POST | `/bms/theatre` | Create a theatre |
| GET | `/bms/theatre/{id}` | Retrieve theatre details |
| POST | `/bms/seats/{id}/layout` | Initialize seat layout |
| POST | `/bms/schedule` | Schedule a movie show |
| GET | `/bms/shows?movieId={id}` | Retrieve movie showtimes |
| GET | `/bms/shows/{showId}/seat` | Retrieve show seat map |
| POST | `/bms/shows/{showId}/holds` | Hold selected seats |
| POST | `/bms/booking/{ref}/confirm` | Confirm booking |
| POST | `/bms/booking/{ref}/cancel` | Cancel booking |
| GET | `/bms/booking` | Retrieve user bookings |
| GET | `/bms/booking/{ref}` | Retrieve booking details |
| POST | `/bms/chat` | Cinema chat assistant |

**API documentation:** The project includes Springdoc OpenAPI dependencies. API documentation can be accessed at `/swagger-ui/index.html` when enabled and available.

---

## 🗄️ Database Design

The project uses MySQL for persistent storage.

The database schema is available in:

```text
sql/catalogue.sql
```

Main database tables include:

- `bms_movie`
- `bms_customer`
- `bms_theatre`
- `bms_theatre_seat`
- `bms_show`
- `bms_show_seat`
- `bms_account`
- `bms_booking`
- `bms_booking_line`
- `bms_claim`

The schema supports movie management, theatre configuration, show scheduling, seat allocation and booking operations.

---

## 📁 Project Structure

```text
BookMyShow/
│
├── src/
│   ├── main/
│   │   ├── java/com/acciojobs/bookmyshow/
│   │   │   ├── Security/
│   │   │   ├── Service/
│   │   │   ├── controller/
│   │   │   ├── entity/
│   │   │   ├── enums/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   └── support/
│   │   │       └── tool/
│   │   │
│   │   └── resources/
│   │       ├── static/cinema/
│   │       └── application.properties
│   │
│   └── test/
│
├── bookmyshow-notifications/
│   └── src/main/
│       └── java/
│
├── sql/
│   └── catalogue.sql
│
├── Dockerfile
├── start.sh
├── settings.xml
├── compose.support-chat.yml
├── pom.xml
└── README.md
```

---

## 🚀 Run the Project Locally

### Prerequisites

Install the following:

- Java 25
- MySQL 8+
- Maven (optional, Maven Wrapper is included)
- Docker (optional)
- Git

### Step 1: Clone the repository

```bash
git clone https://github.com/rutikjagtap/BookMyShow.git

cd BookMyShow
```

### Step 2: Create the database schema

```bash
mysql -u root -p < sql/catalogue.sql
```

### Step 3: Configure environment variables

Configure your MySQL credentials:

```bash
export SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/Bookmyshow"

export SPRING_DATASOURCE_USERNAME="your-username"

export SPRING_DATASOURCE_PASSWORD="your-password"
```

Generate a JWT signing key:

```bash
export BMS_JWT_SECRET_BASE64="$(openssl rand -base64 32)"
```

Configure Kafka credentials and other required external-service settings according to your environment.

The application also uses Ollama for its AI chat functionality. Configure `OLLAMA_BASE_URL` to point to a reachable Ollama server.

### Step 4: Start the Spring Boot application

```bash
./mvnw spring-boot:run
```

### Step 5: Open the application

```text
http://localhost:8080/cinema/index.html
```

### Step 6: Run tests

```bash
./mvnw test
```

---

## 🐳 Docker Deployment

The repository includes a multi-stage Dockerfile.

The build stage uses Maven and Java 25 to package the Spring Boot application.

The runtime stage uses a lightweight Java 25 JRE image and starts the application through `start.sh`.

Build the Docker image:

```bash
docker build -t bookmyshow .
```

Run the container with the required environment variables and external-service configuration:

```bash
docker run --rm \
  -p 8080:10000 \
  -e PORT=10000 \
  -e SPRING_DATASOURCE_URL="your-jdbc-url" \
  -e SPRING_DATASOURCE_USERNAME="your-username" \
  -e SPRING_DATASOURCE_PASSWORD="your-password" \
  -e BMS_JWT_SECRET_BASE64="your-base64-jwt-secret" \
  bookmyshow
```

Additional Kafka, certificate and AI configuration is required for the corresponding integrations.

---

## ☁️ Deployment

**Platform:** Render

**Containerization:** Docker

**Source Code:** GitHub

**Deployment URL:**

https://bookmyshow-3g3e.onrender.com/cinema/index.html

The deployment process uses the GitHub repository and Dockerfile to build and run the Spring Boot application.

---

## 🧪 Testing

The repository contains unit and application tests covering areas such as:

- Customer service.
- Movie cache service.
- Layout service.
- Read service.
- Seat hold service.
- Show read service.
- Booking API.
- Security and authorization.

Run the test suite:

```bash
./mvnw test
```

---

## 🔮 Future Enhancements

- Improve integration and end-to-end test coverage.
- Add comprehensive booking and payment gateway integration.
- Improve Redis availability and caching reliability.
- Enhance booking notification delivery and monitoring.
- Add application health monitoring and observability.
- Improve AI assistant availability in cloud deployment.

---

## 👨‍💻 Author

**Rutik Jagtap**

B.Tech – Computer Science Engineering

**GitHub:** [@rutikjagtap](https://github.com/rutikjagtap)

**Project Repository:** [BookMyShow](https://github.com/rutikjagtap/BookMyShow)

**Live Project:** [Explore BookMyShow](https://bookmyshow-3g3e.onrender.com/cinema/index.html)

---

<p align="center">
  ⭐ If you find this project interesting, consider giving it a star!
</p>
