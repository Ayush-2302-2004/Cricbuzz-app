# 🏏 Krikbuzz Live

A full-stack cricket platform featuring real-time simulated scores, fan interaction, match predictions, and a Gemini-powered cricket assistant.

## Features
- Live scores and ball-by-ball updates via WebSockets
- AI-powered Ask feature for cricket questions
- Match predictions and leaderboard
- Match chat and JWT-based login
- Match simulation

## Tech Stack
React, Vite, Java 21, Spring Boot, MySQL, Flyway, WebSockets, JWT, and Google Gemini.

## Run Locally
1. Clone the repository and create a local MySQL database.
2. Configure `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, and `GEMINI_API_KEY` in the backend environment.
3. From `backend`, run `.\mvnw.cmd spring-boot:run` (or `mvn spring-boot:run`).
4. From the frontend folder, run `npm install` and `npm run dev`.

Keep credentials out of GitHub. The backend runs on port 8080 by default.

## Live Demo
Add your Vercel URL here after deployment.
