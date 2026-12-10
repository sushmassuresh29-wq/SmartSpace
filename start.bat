@echo off
where docker >nul 2>nul
if errorlevel 1 (echo Docker is not installed. Install Docker Desktop first.& exit /b 1)
docker compose version >nul 2>nul
if errorlevel 1 (echo Docker Compose v2 is required.& exit /b 1)
cd /d "%~dp0"
docker compose up --build -d
if errorlevel 1 exit /b 1
echo.
echo SmartSpace is starting.
echo App: http://localhost:3000
echo Swagger: http://localhost:3000/swagger-ui.html
echo Health: http://localhost:3000/actuator/health
echo Demo accounts (password: SmartSpace@2026):
echo   admin@smartspace.dev
echo   faculty@smartspace.dev
echo   student@smartspace.dev
echo.
echo Logs: docker compose logs -f
