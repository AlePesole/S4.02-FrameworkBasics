# 🍎 Fruit API

REST API for managing a fruit shop stock, built with Spring Boot and an in-memory H2 database.

## Technologies

- Java 21
- Spring Boot
- Spring Data JPA
- H2 Database (in-memory)
- Bean Validation
- Maven

## Project Structure

```
src/main/java/cat/itacademy/s04/t02/n01/
├── controllers/    # REST endpoints
├── dto/            # Request and response objects
├── exception/      # Custom exceptions and global error handler
├── model/          # JPA entity
├── repository/     # Data access layer
└── services/       # Business logic
```

## Endpoints

| Method | URL | Description | Success |
|--------|-----|-------------|---------|
| POST | `/fruits` | Create a new fruit | 201 |
| GET | `/fruits` | Get all fruits | 200 |
| GET | `/fruits/{id}` | Get a fruit by id | 200 |
| PUT | `/fruits/{id}` | Update a fruit | 200 |
| DELETE | `/fruits/{id}` | Delete a fruit | 204 |

## Running the Application

```bash
./mvnw spring-boot:run
```

The API will be available at `http://localhost:9000`.

## Running the Tests

```bash
./mvnw test
```

## H2 Console

The H2 web console is available in development at:

```
URL:      http://localhost:9000/h2-console
JDBC URL: jdbc:h2:mem:fruitdb
Username: sa
Password: (empty)
```

## Docker

Build and run the application using the multi-stage Dockerfile:

```bash
docker build -t fruit-api-h2 .
docker run -p 9000:9000 fruit-api-h2
```