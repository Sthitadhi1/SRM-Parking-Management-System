# Architecture

## System Flow

Frontend dashboards call Spring Boot REST APIs for campus availability, reservations, security events, and AI predictions. Spring Boot persists operational data in MySQL, publishes live events over WebSocket, and can call the FastAPI AI engine for model-driven predictions. Redis is configured for deployment caching; local dev falls back to simple cache.

```mermaid
flowchart LR
  React[React SRM Dashboard] --> API[Spring Boot REST API]
  React --> WS[WebSocket Topics]
  API --> MySQL[(MySQL)]
  API --> Redis[(Redis Cache)]
  API --> AI[FastAPI AI Engine]
  AI --> Model[(Saved ML Model)]
  Gate[QR/RFID/ANPR Gate] --> API
  ESP[ESP32 Sensors] --> API
  API --> WS
```

```mermaid
flowchart TD
  Login[JWT Login] --> Role{Role}
  Role --> Student[Student Portal]
  Role --> Faculty[Faculty Reserved Access]
  Role --> Security[Security Dashboard]
  Role --> Admin[Admin Analytics]
  Student --> Recommend[AI Slot Recommendation]
  Faculty --> Recommend
  Recommend --> Reserve[QR Reservation]
  Security --> Verify[QR/RFID/ANPR Verify]
  Verify --> GateEvent[Gate Event Log]
```

## Logical Components

- Student Portal: vehicle registration, slot reservation, QR pass, parking history.
- Faculty Portal: priority zones, smart slot allocation, fast entry.
- Security Dashboard: QR/RFID/ANPR verification, unauthorized alerts, blacklist workflow.
- Admin Dashboard: zone capacity, occupancy, analytics, AI predictions.
- IoT Gateway: ESP32/Arduino-compatible sensor events through `/api/iot/sensor-event`.
- AI Engine: training data generation, RandomForest occupancy prediction, recommendation policy, ANPR simulation.

## Realtime Channels

- `/topic/parking/availability`
- `/topic/security/events`
- `/topic/iot/sensors`
