# OrderFlow Order Service

The Order Service owns order intake and lifecycle for OrderFlow. It persists orders as `PENDING_INVENTORY`, publishes `OrderCreated` through a transactional outbox, and applies inventory outcomes idempotently.

## Planned stack

- Java 21 and Spring Boot 3
- PostgreSQL owned by this service
- Apache Kafka for versioned business events
- Maven

## Development status

Repository bootstrap. Implementation is planned on `feature/orderflow-mvp` after the default branch is initialized.

See the OrderFlow project board: https://github.com/users/bhokarerahul72/projects/1
