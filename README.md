# OrderFlow Order Service

The Order Service owns order intake and lifecycle for OrderFlow. It persists orders as `PENDING_INVENTORY`, publishes `OrderCreated` through a transactional outbox, and applies inventory outcomes idempotently.

## Planned stack

- Java 21 and Spring Boot 3
- PostgreSQL owned by this service
- Apache Kafka for versioned business events
- Maven

## Development status

The first vertical slice is being implemented on `feature/orderflow-mvp`: validated order intake, asynchronous `OrderCreated` publication through a transactional outbox, order outcome handling, and status reads.

## Local run

The service expects PostgreSQL on `localhost:5433` and Kafka on `localhost:9092`. Product setup and a shared Compose environment are maintained in the `orderflow-platform` repository.

```powershell
mvn test
mvn spring-boot:run
```

Create an order with `POST http://localhost:8081/api/v1/orders`; include an `Idempotency-Key` header to make client retries safe.

See the OrderFlow project board: https://github.com/users/bhokarerahul72/projects/1
