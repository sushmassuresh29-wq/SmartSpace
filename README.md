# SmartSpace – AI-Powered Smart Campus Resource Optimization System

SmartSpace is a responsive campus resource platform for room discovery, reservation, equipment inventory, utilization reporting and maintenance intake. It uses React + TypeScript, Spring Boot 3 / Java 21 and PostgreSQL 16.

## Quick start

1. Install Docker Desktop (Docker Compose v2 enabled).
2. Extract this folder and run `start.bat` on Windows or `./start.sh` on macOS/Linux.
3. Open **http://localhost:3000**.
4. Sign in using one of the accounts below.

| Role | Email | Password |
|---|---|---|
| Administrator | admin@smartspace.dev | SmartSpace@2026 |
| Faculty | faculty@smartspace.dev | SmartSpace@2026 |
| Student | student@smartspace.dev | SmartSpace@2026 |

Swagger: http://localhost:3000/swagger-ui.html · Health: http://localhost:3000/actuator/health

> These are development demo credentials. Change passwords and secrets before any public deployment. The included `.env` uses safe local-only defaults, not production secrets.

## Architecture

- **Frontend:** React 18, TypeScript strict mode, Vite, Tailwind CSS, React Router, TanStack Query, Axios, Recharts, React Hook Form-compatible form patterns, Lucide and Sonner.
- **Backend:** Java 21, Spring Boot 3, Spring MVC, Spring Data JPA, Spring Security, BCrypt, JWT, WebSocket/STOMP endpoint, Scheduling, Actuator and springdoc-openapi.
- **Database:** PostgreSQL 16. Flyway migrations install the schema, seed three campuses, eight buildings, 48 rooms and 64 equipment items. The startup seeder creates demo users and 200 historical utilization bookings.
- **Booking integrity:** friendly service-level overlap check plus a PostgreSQL GiST exclusion constraint (`btree_gist`) that rejects overlapping pending/confirmed room reservations under concurrent writes.

See [architecture diagram](docs/architecture.md) and [ER diagram](docs/er-diagram.md).

## Main routes and API

| UI | API |
|---|---|
| Sign in / register | `POST /api/auth/login`, `POST /api/auth/register`, `GET /api/auth/me`, `POST /api/auth/logout` |
| Room directory / CRUD | `GET /api/rooms`, `GET /api/rooms/{id}`, `POST/PUT/DELETE /api/rooms` |
| Availability | `GET /api/rooms/availability?roomId=&start=&end=` |
| AI room suggestions | `POST /api/recommendations` |
| Bookings | `GET /api/bookings/mine`, `GET /api/bookings`, `POST /api/bookings`, `DELETE /api/bookings/{id}` |
| Equipment | `GET /api/equipment`, `GET /api/equipment/search` |
| Analytics | `GET /api/analytics/summary`, `/utilization`, `/heatmap` |
| Maintenance | `GET/POST /api/maintenance` |
| Notifications | `GET /api/notifications`, `GET /api/notifications/unread-count` |
| Campus map | `GET /api/map/resources` |
| Preferences | `GET/PUT /api/preferences` |

WebSocket SockJS/STOMP endpoint: `/ws`; booking and maintenance broadcasts use `/topic/bookings` and `/topic/maintenance`.

## Security and configuration

JWT access tokens expire after 15 minutes; BCrypt hashes passwords; protected endpoints require a bearer token; admin room CRUD is method protected. CORS is configured through `CORS_ORIGINS`. PostgreSQL credentials and the JWT signing secret are environment variables. Never use the committed local defaults in production.

Copy `.env.example` to `.env` and update values. For managed deployments configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ORIGINS`, and `SPRING_PROFILES_ACTIVE=prod` in the platform dashboard.

## Deploy

### Render / Railway

1. Provision managed PostgreSQL and copy its JDBC URL, username and password.
2. Deploy `backend/` as a Docker service using `backend/Dockerfile`; set DB and JWT environment variables, `SERVER_PORT=8080`, and CORS to your frontend origin.
3. Deploy `frontend/` as a Docker service using `frontend/Dockerfile`, or deploy the Vite frontend to Vercel/Netlify. For static hosting set `VITE_API_URL` to the backend `/api` URL and configure SPA fallback to `index.html`.
4. Verify `/actuator/health` and `/swagger-ui.html` before opening the application.

### VPS with Docker Compose + Nginx + Let's Encrypt

1. Install Docker Engine and Compose plugin; clone the repository to the VPS.
2. Set strong secrets in `.env`; set `CORS_ORIGINS` to the HTTPS domain.
3. Run `docker compose up --build -d`; point DNS to the VPS.
4. Put Nginx or a managed reverse proxy in front of port 3000, proxy WebSocket upgrades, and provision TLS with Certbot / Let's Encrypt. Do not expose PostgreSQL publicly.

## Development

See [run-without-docker.md](run-without-docker.md). Backend tests: `cd backend && ./mvnw test`. Frontend: `cd frontend && npm install && npm run build && npm test`.

## Screenshots

Reference designs supplied for this project are used as visual guidance. Add product screenshots to `docs/screenshots/` after running the application; screenshots are intentionally not fabricated.

## Current implementation notes

The application includes the core login, room inventory, booking, availability, recommendation scoring, utilization reporting, maintenance intake, role-gated resource CRUD, responsive dashboard and theme modes. The booking exclusion constraint is enforced by PostgreSQL. Some extended enterprise capabilities described in the original specification—such as fully persisted refresh-token rotation, complete user-specific notification/preferences workflows, equipment checkout CRUD, map tile integration, automated booking reminders, and full Testcontainers/Playwright coverage—remain extension work and are not represented as completed. The WebSocket endpoint and booking/maintenance broadcasts are included; the UI currently uses API query refresh rather than a fully wired STOMP cache subscription.
