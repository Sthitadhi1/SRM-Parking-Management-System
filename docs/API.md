# API Documentation

Swagger is available at `http://localhost:8080/swagger-ui.html`.

Common flows:

1. Login using `POST /api/auth/login`.
2. View campus state using `GET /api/smart-campus/dashboard`.
3. Get live zone availability using `GET /api/smart-campus/zones/availability`.
4. Ask AI for a slot using `POST /api/smart-campus/ai/recommend-slot`.
5. Reserve the slot using `POST /api/smart-campus/reservations`.
6. Security records gate movement using `POST /api/security/gate-event`.

AI engine docs are available at `http://localhost:8000/docs`.
