# Run SmartSpace without Docker

Requirements: Java 21, Maven 3.9+, Node.js 20+, npm, and PostgreSQL 16.

1. Create a PostgreSQL database and user:

```sql
CREATE USER smartspace WITH PASSWORD 'smartspace-local-only';
CREATE DATABASE smartspace OWNER smartspace;
```

2. Start PostgreSQL and set environment variables (PowerShell example):

```powershell
$env:DB_URL='jdbc:postgresql://localhost:5432/smartspace'
$env:DB_USERNAME='smartspace'
$env:DB_PASSWORD='smartspace-local-only'
$env:JWT_SECRET='local-development-secret-key-change-this-32-bytes-minimum'
$env:CORS_ORIGINS='http://localhost:5173,http://localhost:3000'
```

3. Start the backend:

```bash
cd backend
./mvnw spring-boot:run
```

Windows: `mvnw.cmd spring-boot:run` (install Maven first).

4. In another terminal start the frontend:

```bash
cd frontend
npm install
npm run dev
```

Open http://localhost:5173. Swagger UI: http://localhost:8080/swagger-ui.html. Flyway creates the schema and the application seeds the demo accounts on first startup.
