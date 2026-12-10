#!/usr/bin/env bash
set -euo pipefail
if ! command -v docker >/dev/null 2>&1; then echo 'Docker is not installed. Install Docker Desktop or Docker Engine first.'; exit 1; fi
if ! docker compose version >/dev/null 2>&1; then echo 'Docker Compose v2 is required.'; exit 1; fi
cd "$(dirname "$0")"
docker compose up --build -d
printf '\nSmartSpace is starting.\nApp: http://localhost:3000\nSwagger: http://localhost:3000/swagger-ui.html\nHealth: http://localhost:3000/actuator/health\nDemo accounts (password: SmartSpace@2026):\n  admin@smartspace.dev\n  faculty@smartspace.dev\n  student@smartspace.dev\n\nLogs: docker compose logs -f\n'
