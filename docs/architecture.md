# SmartSpace architecture

```mermaid
flowchart LR
  U[Browser / React 18] -->|HTTPS REST + JWT| N[Nginx / SPA]
  U <-->|SockJS / STOMP| N
  N --> API[Spring Boot API]
  API --> SEC[Spring Security + JWT]
  API --> SVC[Controllers / Services / Recommendation Engine]
  SVC --> JPA[Spring Data JPA]
  JPA --> DB[(PostgreSQL 16)]
  DB --> FLY[Flyway schema migrations]
  SVC --> WS[STOMP event publisher]
  WS --> U
```

The React client calls JSON REST endpoints through Axios and caches server state with TanStack Query. The Spring application authenticates requests using short-lived signed JWT access tokens, validates role authorization, and persists campus resources in PostgreSQL. Flyway owns the schema lifecycle. A PostgreSQL GiST exclusion constraint is the final concurrency guard for room booking intervals. The recommendation engine applies deterministic hard filters and weighted ranking to the current room inventory and booking conflicts.
