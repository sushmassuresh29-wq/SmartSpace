# SmartSpace entity relationship diagram

```mermaid
erDiagram
 USERS ||--o{ BOOKINGS : creates
 USERS ||--o{ REFRESH_TOKENS : owns
 USERS ||--o{ MAINTENANCE_ISSUES : reports
 USERS ||--o{ NOTIFICATIONS : receives
 USERS ||--|| USER_PREFERENCES : configures
 CAMPUSES ||--o{ BUILDINGS : contains
 BUILDINGS ||--o{ ROOMS : contains
 BUILDINGS ||--o{ EQUIPMENT : stores
 ROOMS ||--o{ BOOKINGS : reserved_by
 ROOMS ||--o{ ROOM_EQUIPMENT : equipped_with
 EQUIPMENT ||--o{ ROOM_EQUIPMENT : assigned_to
 EQUIPMENT ||--o{ EQUIPMENT_BOOKINGS : reserved_by
 USERS ||--o{ EQUIPMENT_BOOKINGS : checks_out
 USERS ||--o{ AUDIT_LOG : performs
```

Core tables and constraints are defined in `backend/src/main/resources/db/migration/V1__schema.sql`. UUID primary keys and foreign keys maintain referential integrity. Room reservations use half-open `[start,end)` time ranges, allowing one booking to start exactly when another ends.
