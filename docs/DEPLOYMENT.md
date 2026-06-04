# Deployment Guide

## Local Windows

Use `START_PROJECT.bat`.

## Docker

Run:

```bash
docker compose up --build
```

Services:

- MySQL: `3306`
- Redis: `6379`
- Backend: `8080`
- AI Engine: `8000`
- Frontend: `3000`

## Production Notes

- Set a strong `JWT_SECRET`.
- Use managed MySQL and Redis.
- Place uploaded vehicle images in object storage.
- Use HTTPS and restrict CORS origins.
- Replace demo OTP response with email/SMS delivery.
- Add gateway-level rate limiting.
