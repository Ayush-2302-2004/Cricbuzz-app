# Krikbuzz Live

Layers: controller -> service -> repository -> entity, with dto. View: frontend/src/views.

## Run (from this folder)

1. `docker compose up -d` (MySQL)
2. `cd backend && mvn spring-boot:run` (or Run KrikbuzzApplication in the IDE)
3. `cd frontend && npm install && npm run dev`, open http://localhost:5173

Single deploy: `npm run build` in frontend, then package backend.
Admin: set ADMIN_EMAIL and ADMIN_PASSWORD before start.

## Not done

LLM commentary, LLM moderation and Q&A, batter/bowler data, Redis scale-out, full contract tests.

commiting third commit
