@echo off
where mvn >nul 2>nul
if not errorlevel 1 (mvn -f "%~dp0pom.xml" %* & exit /b %errorlevel%)
echo Maven is required. Install Maven 3.9.9 or run this project using Docker Compose.
exit /b 1
