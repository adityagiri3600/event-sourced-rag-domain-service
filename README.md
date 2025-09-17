# EventRAG Toy Domain Service

Toy domain for EventRAG. Owns Events and RSVPs, exposes a small REST API, and emits domain events.

This repo will be the first microservice in a multi-service architecture.

## Local setup (recommended)

We separate the event store and projections into two local Postgres databases.
Run Postgres and Localstack, then start the app with the `local` profile:

```bash
docker compose up
SPRING_PROFILES_ACTIVE=local mvn spring-boot:run
```
