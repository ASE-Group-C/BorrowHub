# Application setup

```mermaid
flowchart TB
    Browser[Browser] --> |localhost:8000| Proxy[Nginx reverse proxy :80]
    Proxy --> |/borrower-hub/api/...| App[Spring Boot :8080]
    Proxy --> |All other paths| Frontend[Nginx serving Angular files :80]
```

# BorrowHub

To run the build:
```bash
mvn clean verify
```