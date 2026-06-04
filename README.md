# Smart Parking Reservation and Space Optimization System

Production-style full-stack smart parking ecosystem for a generic smart-city campus. The project upgrades the original Spring Boot parking CRUD system into a realtime parking reservation and space optimization platform with role-based access, AI allocation, QR/RFID-ready entry, ANPR simulation, WebSocket updates, dashboards, and one-click Windows startup.

## Modules

- **Backend:** Java 17, Spring Boot 3, JPA, MySQL, Spring Security, JWT, WebSocket, validation, async/cache support, Swagger/OpenAPI.
- **Frontend:** React + Vite, Tailwind CSS, Framer Motion, Recharts, React Three Fiber, futuristic dark dashboards, and an interactive 3D parking digital twin.
- **AI Engine:** Python FastAPI, scikit-learn training pipeline, dataset generator, availability prediction, congestion scoring, slot recommendation, ANPR-ready API.
- **DevOps:** Docker Compose for MySQL, Redis, backend, frontend, and AI engine.

## Parking Zones

The system uses original generic parking zones only: Zone A, Zone B, Zone C, Faculty Zone, Visitor Zone, and EV Zone. It does not use real campus photographs, copyrighted maps, real building replicas, or exact campus renderings.

## Demo Accounts

All seeded demo users use password `srm@12345`.

- `admin@smartparking.local` - ADMIN
- `security@smartparking.local` - SECURITY
- `professor@smartparking.local` - PROFESSOR
- `student@smartparking.local` - STUDENT

## One-Click Windows Startup

Double-click:

```bat
START_PROJECT.bat
```

It starts the AI engine, backend, frontend, and opens `http://localhost:3000`.

Individual scripts:

- `START_BACKEND.bat`
- `START_FRONTEND.bat`
- `START_AI_ENGINE.bat`

## Manual Startup

Backend:

```bash
mvn spring-boot:run
```

Frontend:

```bash
cd frontend
npm install
npm run dev
```

AI engine:

```bash
cd ai-engine
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
python generate_dataset.py
python train.py
uvicorn app.main:app --host 0.0.0.0 --port 8000
```

Docker:

```bash
docker compose up --build
```

## URLs

- Frontend: `http://localhost:3000`
- Backend Swagger: `http://localhost:8080/swagger-ui.html`
- AI Engine Docs: `http://localhost:8000/docs`
- WebSocket endpoint: `http://localhost:8080/ws/parking` with SockJS/STOMP topics `/topic/parking/availability` and `/topic/parking/slots`

## Key APIs

- `POST /api/auth/login`
- `POST /api/auth/register`
- `GET /api/smart-campus/dashboard`
- `GET /api/smart-campus/zones/availability`
- `POST /api/smart-campus/ai/recommend-slot`
- `GET /api/smart-campus/ai/predictions`
- `POST /api/smart-campus/reservations`
- `POST /api/security/gate-event`
- `POST /api/security/anpr`
- `POST /api/iot/sensor-event`

## Database

Run `database/schema.sql`, then `database/seed.sql` in MySQL. Spring Boot also seeds core smart-campus zones and demo accounts when missing.

## System Summary

This project presents an AI-driven smart parking management system for smart-city campus environments. The system integrates role-based digital parking passes, live occupancy monitoring, QR/RFID-ready gate verification, ANPR-assisted security workflows, IoT sensor ingestion, and machine-learning-based congestion prediction. The recommendation policy prioritizes professors, EV charging, visitors, and overflow routing while reducing parking search time. The prototype uses Spring Boot, React, MySQL, Redis, WebSocket, React Three Fiber, and FastAPI ML services to demonstrate a scalable smart parking architecture.
