# ⚽ Soccer AI Predictor

Plataforma web de predicciones deportivas impulsada por IA.

## Arquitectura (Monorepo)

```
/soccer-ai-predictor
├── /backend     Java 21 · Spring Boot 3 · PostgreSQL 16 · langchain4j (Gemini)
├── /frontend    Angular · Signals · Tailwind 4
├── /.github     Workflows CI/CD (GHCR + VPS, GitHub Pages)
├── /nginx       Reverse proxy TLS (certbot)
├── docker-compose.yml      Producción (VPS)
└── docker-compose.dev.yml  Desarrollo local (PostgreSQL)
```

## Desarrollo local

```bash
# Base de datos
docker compose -f docker-compose.dev.yml up -d

# Backend (requiere Java 21)
cd backend && ./mvnw spring-boot:run

# Frontend
cd frontend && npm install && npm start
```

Variables de entorno del backend: `GEMINI_API_KEY`, `JWT_SECRET`, `AES_SECRET_KEY`, `DB_*` (ver `backend/src/main/resources/application.yml`).

- Swagger UI (solo dev): http://localhost:8080/swagger-ui.html
- Frontend: http://localhost:4200

## Despliegue

- **Backend:** push a `main` → build imagen Docker → GHCR → SSH al VPS (`.github/workflows/deploy-backend.yml`).
- **Frontend:** push a `main` → build Angular → GitHub Pages (`.github/workflows/deploy-frontend.yml`).
