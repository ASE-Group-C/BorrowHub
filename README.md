# BorrowHub

To run the build:
```bash
mvn clean verify
```

## Application setup

The Spring Boot application serves both the API and the Angular frontend. The `deploy` module
packages them into one executable JAR.

```mermaid
flowchart TB
    Browser[Browser] --> |localhost:8000/borrower-hub/| App[Spring Boot :8080]
```

To run it with Docker:
```bash
docker compose up --build
```
